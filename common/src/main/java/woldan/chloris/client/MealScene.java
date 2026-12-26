/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Where everything stands in front of the eye: plate, bowl or pan, fork, spoon or bread, the tea glass, the arms, and the same on a table.
 * In: a Portion and a Move of core/MealCurve. Out: drawings for platform/client/HandScene, or for the Pen of a table.
 * INVARIANT: touches no class of the game, so the preview can draw every scene without it.
 * INVARIANT: the drawings copy what they need, since 1.21.9 they run after this method.
 * INVARIANT: glass that can be seen through is drawn last, what lies behind it must be there already.
 */
package woldan.chloris.client;

import java.util.function.Consumer;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import woldan.chloris.core.BiteStyle;
import woldan.chloris.core.ChlorisConfig;
import woldan.chloris.core.Mesh;
import woldan.chloris.core.MealCurve;
import woldan.chloris.core.Portion;
import woldan.chloris.core.Serving;
import woldan.chloris.core.Tableware;
import woldan.chloris.platform.client.HandScene;
import woldan.chloris.platform.client.Pen;

public final class MealScene {
    private static final int NEAR = Tableware.NEAR;

    private MealScene() {
    }

    private static double mix(double from, double to, double part) {
        return from + (to - from) * part;
    }

    /** Everything one hand shows. side is 1 for the right arm and -1 for the left one, carried is true when the dish is in the hand already. */
    static void set(HandScene scene, Portion food, BiteStyle style, MealCurve.Move move, double side, boolean carried) {
        if (food.serving == Serving.HAND) {
            held(scene, food, style, move, side, carried);
        } else if (food.serving.drink()) {
            glass(scene, food, style, move, side, carried);
        } else {
            served(scene, food, style, move, side, carried);
        }
    }

    // ---------------------------------------------------------------- in front of the own player

    static Mesh ware(Portion food, int sides) {
        return food.serving == Serving.PAN ? Tableware.pan(sides) : food.serving.deep() ? Tableware.bowl(food.blue(), sides) : Tableware.plate(food.blue(), sides);
    }

    /**
     * Plate, bowl or pan in one hand, fork, spoon or bread in the other. A carried dish starts in the hand that eats, with the fork on it,
     * and the other hand takes it over. Otherwise all of it comes from below.
     */
    private static void served(HandScene scene, Portion food, BiteStyle style, MealCurve.Move move, double side, boolean carried) {
        Serving serving = food.serving;
        int all = serving.bites(style);
        double down = (1.0 - move.raise()) * 0.75;
        double near = carried ? move.raise() : 1.0;
        double t = carried ? move.tool() : 1.0;
        double size = mix(0.64, 1.0, near);
        Vector3f dish = carried ? new Vector3f((float) (0.64 * side), -0.43F, -1.02F).lerp(new Vector3f((float) (-0.10 * side), -0.42F, -1.0F), (float) near)
                : new Vector3f((float) (-0.10 * side), (float) (-0.42 - down), -1.0F);
        boolean deep = serving.deep();
        boolean flat = !deep && serving != Serving.PAN;
        // From here on all numbers in the dish are the ones of Tableware
        Matrix4f in = new Matrix4f().translate(dish).rotateX((float) Math.toRadians(deep ? 20 : 26)).scale((float) ((deep ? 0.68 : flat ? 0.80 : 0.70) * size)).translate(0.0F, deep ? -0.0625F : -0.04F, 0.0F);
        Mesh ware = ware(food, NEAR);
        Mesh meal = food.served((double) move.bites() / all, true, side < 0);
        scene.draw(pen -> {
            pen.apply(in).draw(ware).draw(meal);
            if (flat) {
                // Bread belongs to every meal
                pen.move(-side * 0.44, 0.10, -0.26).turn('y', side * 35).turn('x', -8).scale(0.86).draw(Tableware.bread());
            }
        });
        int bite = Math.min(all - 1, move.loaded() ? move.bites() - 1 : move.bites());
        double[] food3 = food.touch(bite, all, side < 0);
        Vector3f touch = in.transformPosition(new Vector3f((float) food3[0], (float) food3[1], (float) food3[2]).div(16.0F));
        Vector3f lips = new Vector3f((float) (side * 0.03), -0.19F, -0.38F);
        double m = move.mouth();
        Vector3f tip = new Vector3f(touch).lerp(lips, (float) m);
        double away = carried ? 0.0 : 1.0 - move.tool();
        tip.y += (float) (Math.sin(Math.PI * m) * 0.05 - away * 0.8);
        tip.x += (float) (side * away * 0.35);
        tip.z += (float) (0.03 * move.push());
        // A fork stands in the food and lies flat at the mouth, a spoon must not tip
        double steep = serving == Serving.SPOON ? 0.50 : serving.bread() ? 0.45 : 0.75;
        Vector3f along = new Vector3f((float) (side * 0.62), (float) steep, 0.58F).normalize()
                .lerp(new Vector3f((float) (side * 0.90), -0.16F, -0.30F).normalize(), (float) m).normalize();
        // On a carried dish it lies on the rim, or leans in the bowl, until the hand takes it
        Vector3f rest = in.transformPosition(deep ? new Vector3f((float) side * 2.6F, 4.6F, 2.0F).div(16.0F) : new Vector3f((float) side * 1.6F, 2.2F, 5.6F).div(16.0F));
        Vector3f lies = in.transformDirection(deep ? new Vector3f((float) side * 0.80F, 0.52F, 0.10F) : new Vector3f((float) side * 0.97F, 0.03F, -0.16F)).normalize();
        tip = rest.lerp(tip, (float) t);
        along = lies.lerp(along, (float) t).normalize();
        double wide = mix(size, 1.0, t);
        Mesh piece = move.loaded() ? food.bite(move.taken()) : Mesh.NOTHING;
        Matrix4f place = frame(tip, along);
        scene.draw(pen -> {
            pen.apply(place).scale((serving.bread() ? 0.62 : 0.60) * wide);
            if (serving.bread()) {
                pen.move(0, -0.03, 0.10).draw(Tableware.slice()).move(0, 0.055, -0.07).draw(piece);
            } else if (serving == Serving.SPOON) {
                pen.draw(Tableware.spoon()).move(0, 0.005, 0.10).draw(piece);
            } else {
                pen.draw(Tableware.fork()).move(0, 0.0, 0.03).draw(piece);
            }
        });
        Vector3f grip = new Vector3f(along).mul((float) ((serving.bread() ? 0.14 : 0.50) * wide)).add(tip);
        Vector3f edge = new Vector3f(dish).add((float) (side * (deep ? 0.33 : 0.40) * size), -0.05F, 0.12F);
        scene.arm(side > 0, new Vector3f((float) (side * mix(1.15, 0.95, t)), -0.95F, -0.10F), edge.lerp(grip, (float) t));
        if (!carried || move.raise() > 0.01) {
            scene.arm(side < 0, new Vector3f((float) (side * -0.75), (float) (-1.05 - down), -0.05F),
                    new Vector3f((float) (side * (-0.10 - (deep ? 0.33 : 0.42))), (float) (-0.45 - down), -0.88F));
        }
    }

    /** Bread, fruit and all that is eaten without a fork. */
    private static void held(HandScene scene, Portion food, BiteStyle style, MealCurve.Move move, double side, boolean carried) {
        double eaten = (double) move.taken() / style.bites();
        double push = move.push() * Math.max(0.35, ChlorisConfig.Eating.INTENSITY.get());
        double down = (1.0 - move.raise()) * 0.8;
        // It wanders up while it gets shorter, so the edge stays at the mouth
        Vector3f place = new Vector3f((float) (side * 0.09), (float) (-0.22 - down + 0.10 * eaten + 0.03 * push), (float) (-0.72 + 0.10 * push));
        double near = carried ? move.raise() : 1.0;
        if (carried) {
            place = new Vector3f((float) (side * 0.60), -0.40F, -0.90F).lerp(place.add(0.0F, (float) down, 0.0F), (float) near);
        }
        Vector3f at = place;
        Mesh body = food.held(eaten, true);
        scene.draw(pen -> pen.move(at.x, at.y, at.z).turn('y', side * -24).turn('x', -14 + 10 * push).turn('z', side * (-8 + 4 * push)).scale(mix(0.40, 0.46, near))
                .turn('x', 90).draw(body));
        scene.arm(side > 0, new Vector3f((float) (side * mix(1.05, 0.62, near)), -0.95F, -0.20F), new Vector3f(at).add((float) (side * 0.09), -0.13F, 0.05F));
    }

    /** Tea in its slim waisted glass, coffee in a small cup. The other hand keeps the saucer. */
    private static void glass(HandScene scene, Portion food, BiteStyle style, MealCurve.Move move, double side, boolean carried) {
        Serving serving = food.serving;
        double left = 1.0 - (double) move.taken() / style.bites();
        double down = (1.0 - move.raise()) * 0.75;
        double m = move.mouth();
        double near = carried ? move.raise() : 1.0;
        double size = mix(0.86, 1.0, near);
        Vector3f dish = carried ? new Vector3f((float) (0.58 * side), -0.43F, -0.92F).lerp(new Vector3f((float) (-0.12 * side), -0.40F, -0.86F), (float) near)
                : new Vector3f((float) (-0.12 * side), (float) (-0.40 - down), -0.86F);
        Vector3f stands = new Vector3f(dish).add(0.0F, 0.022F, 0.0F);
        Vector3f lips = new Vector3f((float) (side * 0.02), -0.28F, -0.58F);
        Vector3f place = new Vector3f(stands).lerp(lips, (float) m);
        place.y += (float) (Math.sin(Math.PI * m) * 0.06);
        double tip = m * (14.0 + 16.0 * (1.0 - left)) + 16.0 * Math.max(0.0, move.push());
        Consumer<Pen> stand = pen -> pen.move(place.x, place.y, place.z).turn('x', 14.0 * (1.0 - m) + tip).scale(0.52 * size);
        boolean through = scene.seeThrough();
        scene.draw(pen -> {
            pen.keep().move(dish.x, dish.y, dish.z).turn('x', 14).scale(0.62 * size);
            if (serving != Serving.COPPER) {
                pen.draw(Tableware.saucer(30)).draw(Tableware.sweet(serving, side > 0));
                // The spoon waits on the saucer
                pen.move(side * 0.215, 0.10, 0.17).turn('y', side * 62).turn('x', 4).scale(0.42).draw(Tableware.spoon());
            }
            pen.back();
            stand.accept(pen);
            drink(pen, food, left, side, NEAR, !through);
        });
        // Carried by the edge of the saucer, a copper cup by its side
        Vector3f rest = !carried ? new Vector3f((float) (side * 0.55), -1.1F, -0.4F)
                : serving == Serving.COPPER ? new Vector3f(dish).add((float) (side * 0.12), 0.10F, 0.03F) : new Vector3f(dish).add((float) (side * 0.19), -0.03F, 0.08F);
        scene.arm(side > 0, new Vector3f((float) (side * mix(1.0, 0.80, carried ? move.tool() : 1.0)), -0.90F, -0.15F), new Vector3f(place).add((float) (side * 0.14), 0.12F, 0.03F)
                .lerp(rest, (float) (1.0 - move.tool())));
        if (!carried || move.raise() > 0.01) {
            scene.arm(side < 0, new Vector3f((float) (side * -0.72), (float) (-1.0 - down), -0.05F),
                    new Vector3f((float) (side * -0.34), (float) (-0.43 - down), -0.78F));
        }
        if (through && serving == Serving.GLASS) {
            scene.clear(pen -> {
                stand.accept(pen);
                pen.toEye().draw(Tableware.glass(true, NEAR));
            });
        }
    }

    /** Glass, cup or copper cup with what is in it. lines draws the glass by its outlines, otherwise it is left out and must follow. */
    static void drink(Pen pen, Portion food, double left, double side, int sides, boolean lines) {
        if (food.serving == Serving.GLASS) {
            pen.keep().toEye().draw(Tableware.tea(food.color(), food.light(), left, sides)).draw(Tableware.brim(sides));
            if (lines) {
                pen.draw(Tableware.glass(false, sides));
            }
            pen.back();
        } else if (food.serving == Serving.COPPER) {
            pen.draw(Tableware.mug(sides)).draw(Tableware.cold(food.color(), left, sides));
        } else {
            pen.draw(Tableware.cup(side > 0 ? 1 : -1, sides)).draw(Tableware.coffee(food.color(), left, sides));
        }
    }

    /** z runs from the tip to the end of the handle, y stays up as far as it can. */
    static Matrix4f frame(Vector3f tip, Vector3f along) {
        Vector3f x = new Vector3f(0.0F, 1.0F, 0.0F).cross(along).normalize();
        Vector3f y = new Vector3f(along).cross(x).normalize();
        return new Matrix4f(x.x, x.y, x.z, 0.0F, y.x, y.y, y.z, 0.0F, along.x, along.y, along.z, 0.0F, tip.x, tip.y, tip.z, 1.0F);
    }

    // ---------------------------------------------------------------- on a table

    /** One plate on a table in the world, on the ground around the middle, its near side to the south. bare is without a plate, as in the oven. */
    static void laid(Pen pen, Portion food, double eaten, boolean bare, boolean fine, boolean lines) {
        Serving serving = food.serving;
        int sides = Tableware.TABLE;
        if (!fine && serving != null) {
            pen.scale(serving.drink() ? 0.40 : 0.27).draw(food.far(eaten, bare));
        } else if (bare) {
            pen.scale(0.29).move(0, -0.02, 0).draw(food.served(eaten, false, false));
        } else if (serving == null) {
            // A bottle stands upright and gets emptier with its picture
            pen.scale(0.32).move(0, 0.46, 0).turn('x', 90).draw(food.held(eaten, false));
        } else if (serving.drink()) {
            pen.scale(0.40);
            if (serving != Serving.COPPER) {
                pen.draw(Tableware.saucer(20)).draw(Tableware.sweet(serving, true));
                pen.move(0, Tableware.SAUCER_FLOOR / 16.0, 0);
            }
            drink(pen, food, 1.0 - eaten, 1.0, sides, lines);
        } else {
            pen.scale(serving.deep() ? 0.265 : serving == Serving.PAN ? 0.255 : 0.27).draw(ware(food, sides)).draw(food.served(eaten, false, false));
        }
    }

    /** The glass around the tea of laid(), for games that can see through it. */
    static void clear(Pen pen, Portion food, boolean fine) {
        if (fine && food.serving == Serving.GLASS) {
            pen.scale(0.40).move(0, Tableware.SAUCER_FLOOR / 16.0, 0).toEye().draw(Tableware.glass(true, Tableware.TABLE));
        }
    }
}
