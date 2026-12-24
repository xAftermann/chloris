/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Sets the table in front of the own player: tile patterned plate or bowl, the food as a solid body, fork, spoon, bread,
 * the slim waisted tea glass, and both arms.
 * Before the meal the same dish is carried in the hand, and from there it comes to the middle.
 * In: what is held or eaten and how far it is. Out: shapes for platform/client/HandScene.
 * INVARIANT: false means that nothing was drawn and the hand of the game stays.
 * INVARIANT: only a look, the item, its time and the server know nothing of it.
 * INVARIANT: the drawings copy what they need, since 1.21.9 they run after this method.
 */
package woldan.chloris.client;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import woldan.chloris.core.BiteStyle;
import woldan.chloris.core.ChlorisConfig;
import woldan.chloris.core.Lump;
import woldan.chloris.core.MealCurve;
import woldan.chloris.core.Serving;
import woldan.chloris.platform.client.HandScene;
import woldan.chloris.platform.client.Pen;
import woldan.chloris.platform.client.UseLook;

public final class MealTable {
    private static final int WHITE = 0xF4F1E8;
    private static final int COBALT = 0x24479C;
    private static final int TURQUOISE = 0x2A9DA6;
    private static final int CORAL = 0xC8402C;
    private static final int COPPER = 0xC67A4A;
    private static final int STEEL = 0xD3D7DD;
    private static final int CRUST = 0xC58A44;
    private static final int CRUMB = 0xF1DDB0;
    private static final Lump PLATE = plate(18, 9.0);
    private static final Lump SAUCER = plate(12, 6.0);
    private static final Lump BOWL = bowl();
    /** The solid look of every food seen so far. */
    private static final Map<String, Food> FOODS = new HashMap<>();
    private static Object packs;
    /** How far the last meal had come to the middle and when that was, a meal that is stopped goes back from there. */
    private static double lifted;
    private static long liftedAt;

    /** body is null when there is no picture and no color to work with. */
    private record Food(Lump body, int[] colors) {
    }

    private MealTable() {
    }

    /** The serving of a stack, null when the table is switched off or the food stays in the hand as the game draws it. */
    public static Serving serving(ItemStack stack, BiteStyle style) {
        return style == null || !ChlorisConfig.Eating.TABLE.get() ? null : Serving.of(UseLook.path(stack), style);
    }

    /** The serving of a stack that is shown as a dish while it is only held, null for the picture of the game. A plate that is planted or built with would be odd. */
    static Serving carried(ItemStack stack) {
        Serving serving = stack.isEmpty() || !ChlorisConfig.Eating.CARRIED.get() ? null : serving(stack, EatingEngine.style(stack));
        return serving != Serving.HAND && stack.getItem() instanceof BlockItem ? null : serving;
    }

    private static double side(AbstractClientPlayer player, InteractionHand hand) {
        // 1 for the right arm, -1 for the left one
        return player.getMainArm() == HumanoidArm.RIGHT == (hand == InteractionHand.MAIN_HAND) ? 1.0 : -1.0;
    }

    /** True when the table or the carried dish is there and the game must not draw this hand. sink and swing are the ones of the game. */
    public static boolean draw(HandScene scene, AbstractClientPlayer player, float partial, InteractionHand hand, ItemStack held, float sink, float swing) {
        if (player.isInvisible() || player.isScoping() || player != Minecraft.getInstance().player) {
            return false;
        }
        return player.isUsingItem() && meal(scene, player, partial, hand) || carry(scene, player, hand, held, sink, swing);
    }

    private static boolean carry(HandScene scene, AbstractClientPlayer player, InteractionHand hand, ItemStack stack, float sink, float swing) {
        Serving serving = carried(stack);
        if (serving == null) {
            return false;
        }
        Food food = food(stack, serving);
        if (food.body == null && !serving.drink()) {
            return false;
        }
        double side = side(player, hand);
        double back = Math.max(0.0, lifted * (1.0 - (System.nanoTime() - liftedAt) / 2.5e8));
        scene.follow(side, sink, swing);
        set(scene, food, serving, EatingEngine.style(stack), new MealCurve.Move(back, 0.0, back, 0, 0, 0.0), side, true);
        scene.end();
        return true;
    }

    private static void set(HandScene scene, Food food, Serving serving, BiteStyle style, MealCurve.Move move, double side, boolean carried) {
        if (serving == Serving.HAND) {
            held(scene, food, style, move, side, carried);
        } else if (serving.drink()) {
            glass(scene, food, serving, style, move, side, carried);
        } else {
            served(scene, food, serving, style, move, side, carried);
        }
    }

    private static boolean meal(HandScene scene, AbstractClientPlayer player, float partial, InteractionHand hand) {
        ItemStack stack = player.getUseItem();
        BiteStyle style = EatingEngine.style(stack);
        Serving serving = serving(stack, style);
        if (serving == null) {
            return false;
        }
        Food food = food(stack, serving);
        if (food.body == null && !serving.drink()) {
            return false;
        }
        if (hand == player.getUsedItemHand()) {
            MealCurve.Move move = MealCurve.move(serving, style, UseLook.progress(player, stack, partial));
            lifted = Math.min(1.0, move.raise());
            liftedAt = System.nanoTime();
            set(scene, food, serving, style, move, side(player, hand), carried(stack) != null);
        }
        return true;
    }

    /** One plate on a table in the world. serving is null for bottles and all that stands as it is. */
    record Laid(Food food, Serving serving, double eaten, boolean bare, boolean fine) {
    }

    /** bare is without a plate, as in the oven. fine is for tables close by. */
    static Laid laid(ItemStack stack, double eaten, boolean bare, boolean fine) {
        Serving serving = bare ? Serving.FORK : Serving.of(UseLook.path(stack), EatingEngine.nature(stack));
        return new Laid(food(stack, serving), serving, eaten, bare, fine);
    }

    /** Stands on the ground around the middle, its near side to the front. */
    static void draw(Pen pen, Laid laid) {
        Serving serving = laid.serving;
        Food food = laid.food;
        if (!laid.fine) {
            if (!laid.bare) {
                pen.color(COBALT).block(-2.9, 0, -2.0, 2.9, 0.4, 2.0).block(-2.0, 0, -2.9, 2.0, 0.4, 2.9);
            }
            double high = serving == null || serving.drink() ? 3.2 : 1.4;
            double wide = high > 2 ? 0.9 : 2.1;
            pen.color(food.colors[0]).block(-wide, 0.4, -wide, wide, 0.4 + high * (1.0 - 0.7 * laid.eaten), wide);
        } else if (laid.bare) {
            pen.scale(0.29);
            lump(pen, food.body, laid.eaten, 0.7, false);
        } else if (serving == null) {
            // A bottle stands upright and gets emptier with its picture
            pen.scale(0.32).move(0, 0.46, 0).turn('x', 90);
            lump(pen, food.body, laid.eaten, 0.5, true);
        } else if (serving == Serving.COPPER) {
            pen.scale(0.42);
            copper(pen, food.colors[0], 1.0 - laid.eaten);
        } else if (serving.drink()) {
            pen.scale(0.40);
            lump(pen, SAUCER, 0.0, 1.0, false);
            pen.move(0, 0.06, 0);
            if (serving == Serving.GLASS) {
                small(pen, food.colors[0], 1.0 - laid.eaten);
            } else {
                cup(pen, food.colors[0], 1.0 - laid.eaten, 1.0);
            }
        } else if (serving.deep()) {
            pen.scale(0.34).move(0, 0.125, 0);
            bowl(pen, food, serving, laid.eaten, 5.4 - 3.4 * laid.eaten);
        } else {
            pen.scale(0.34);
            lump(pen, PLATE, 0.0, 1.0, false);
            pen.move(0, 0.075, 0).scale(serving == Serving.HAND ? 0.80 : 0.86);
            lump(pen, food.body, laid.eaten, serving == Serving.HAND ? 0.8 : 1.0, false);
        }
    }

    private static Food food(ItemStack stack, Serving serving) {
        Object now = Minecraft.getInstance().getResourceManager().listPacks().map(pack -> pack.packId()).toList();
        if (!now.equals(packs)) {
            packs = now;
            FOODS.clear();
        }
        String path = UseLook.path(stack);
        // The oven shows something that is held as if it lay on a plate
        return FOODS.computeIfAbsent(serving + " " + UseLook.namespace(stack) + ":" + path, name -> {
            int[] picture = HandScene.picture(UseLook.namespace(stack), path);
            int[] known = EatingEngine.colors(stack);
            if (serving != null && serving.drink()) {
                return new Food(null, known);
            }
            int[] vessel = HandScene.picture("minecraft", "bowl");
            if (serving != null && (serving.deep() || picture != null && EatingEngine.inBowl(stack))) {
                boolean wet = serving == Serving.SPOON || serving == Serving.BREAD;
                int[] colors = EatingEngine.inBowl(stack) ? mixed(known, wet) : picture == null ? known : Lump.colors(picture, vessel, known);
                return new Food(Lump.heap(colors, serving.deep() ? 6.6 : 6.2, serving == Serving.FORK_BOWL ? 3.0 : wet ? 0.4 : 4.0, path.hashCode()), colors);
            }
            if (picture == null) {
                return new Food(null, known);
            }
            boolean stands = serving == null || serving == Serving.HAND;
            Lump body = Lump.puff(picture, stands ? 4.5 : 3.2, stands);
            return new Food(body.empty() ? null : body, Lump.colors(picture, null, known));
        });
    }

    /** The bowls of Chloris have glazes of many colors, so their food takes the two colors of the dish. A soup is calmer than a pilaf. */
    private static int[] mixed(int[] known, boolean wet) {
        int main = known[0] | 0xFF000000;
        int second = known[known.length - 1] | 0xFF000000;
        int light = Lump.shade(main, 1.05) | 0xFF000000;
        int dark = Lump.shade(main, 0.93) | 0xFF000000;
        return wet ? new int[] {main, main, light, main, dark, main, second} : new int[] {main, light, dark, main, second, second};
    }

    // ---------------------------------------------------------------- scenes

    private static double mix(double from, double to, double part) {
        return from + (to - from) * part;
    }

    /**
     * Plate or bowl in one hand, fork, spoon or bread in the other. A carried dish starts in the hand that eats, with the fork in it,
     * and the other hand takes it over. Otherwise all of it comes from below.
     */
    private static void served(HandScene scene, Food food, Serving serving, BiteStyle style, MealCurve.Move move, double side, boolean carried) {
        int all = serving.bites(style);
        double eaten = (double) move.bites() / all;
        double down = (1.0 - move.raise()) * 0.75;
        double near = carried ? move.raise() : 1.0;
        double t = carried ? move.tool() : 1.0;
        double size = mix(0.64, 1.0, near);
        Vector3f dish = carried ? new Vector3f((float) (0.64 * side), -0.43F, -1.02F).lerp(new Vector3f((float) (-0.10 * side), -0.42F, -1.0F), (float) near)
                : new Vector3f((float) (-0.10 * side), (float) (-0.42 - down), -1.0F);
        boolean deep = serving.deep();
        double level = deep ? 5.4 - 3.4 * eaten : 1.2;
        scene.draw(pen -> {
            pen.move(dish.x, dish.y, dish.z).turn('x', deep ? 20 : 26).scale((deep ? 0.68 : 0.80) * size);
            if (deep) {
                bowl(pen, food, serving, eaten, level);
            } else {
                pen.keep().move(0, -0.04, 0);
                lump(pen, PLATE, 0.0, 1.0, false);
                pen.back().keep().move(0, level / 16.0 - 0.04, 0).scale(0.86);
                lump(pen, food.body, eaten, 1.0, false);
                pen.back();
                // Bread belongs to every meal
                pen.move(-side * 0.40, 0.045, -0.20).turn('y', side * 35).scale(0.95);
                bread(pen);
            }
        });
        // Every bite starts where the last one ended, from the near right to the far left
        double walk = all < 2 ? 0.0 : (double) Math.min(all - 1, move.loaded() ? move.bites() - 1 : move.bites()) / (all - 1);
        Vector3f touch = new Vector3f(dish).add((float) (side * (0.12 - 0.20 * walk)), (float) (deep ? 0.10 + 0.04 * level - 0.20 : 0.11), (float) (0.13 - 0.18 * walk));
        Vector3f lips = new Vector3f((float) (side * 0.03), -0.19F, -0.38F);
        double m = move.mouth();
        Vector3f tip = new Vector3f(touch).lerp(lips, (float) m);
        double away = carried ? 0.0 : 1.0 - move.tool();
        tip.y += (float) (Math.sin(Math.PI * m) * 0.05 - away * 0.8);
        tip.x += (float) (side * away * 0.35);
        tip.z += (float) (0.03 * move.push());
        // A fork stands in the food and lies flat at the mouth, a spoon must not tip
        double steep = serving == Serving.SPOON ? 0.50 : serving == Serving.BREAD ? 0.45 : 0.75;
        Vector3f along = new Vector3f((float) (side * 0.62), (float) steep, 0.58F).normalize()
                .lerp(new Vector3f((float) (side * 0.90), -0.16F, -0.30F).normalize(), (float) m).normalize();
        // A carried fork leans in the food until the hand takes it
        tip = new Vector3f(dish).add(new Vector3f((float) (side * 0.10), deep ? 0.13F : 0.11F, 0.06F).mul((float) size)).lerp(tip, (float) t);
        double wide = mix(size, 1.0, t);
        double length = (serving == Serving.BREAD ? 0.14 : 0.47) * wide;
        boolean loaded = move.loaded();
        int number = move.taken();
        Matrix4f place = frame(tip, along);
        scene.draw(pen -> {
            pen.apply(place).scale((serving == Serving.BREAD ? 0.62 : 0.60) * wide);
            if (serving == Serving.BREAD) {
                pen.keep().move(0, -0.05, 0.06);
                bread(pen);
                pen.back();
            } else if (serving == Serving.SPOON) {
                spoon(pen);
            } else {
                fork(pen);
            }
            if (loaded) {
                piece(pen, food.colors, number, serving);
            }
        });
        Vector3f grip = new Vector3f(along).mul((float) length).add(tip);
        Vector3f edge = new Vector3f(dish).add((float) (side * (deep ? 0.33 : 0.40) * size), -0.05F, 0.12F);
        scene.arm(side > 0, new Vector3f((float) (side * mix(1.15, 0.95, t)), -0.95F, -0.10F), edge.lerp(grip, (float) t));
        if (!carried || move.raise() > 0.01) {
            scene.arm(side < 0, new Vector3f((float) (side * -0.75), (float) (-1.05 - down), -0.05F),
                    new Vector3f((float) (side * (-0.10 - (deep ? 0.33 : 0.42))), (float) (-0.45 - down), -0.88F));
        }
    }

    /** Bread, fruit and all that is eaten without a fork. */
    private static void held(HandScene scene, Food food, BiteStyle style, MealCurve.Move move, double side, boolean carried) {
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
        scene.draw(pen -> {
            pen.move(at.x, at.y, at.z).turn('y', side * -24).turn('x', -14 + 10 * push).turn('z', side * (-8 + 4 * push)).scale(mix(0.40, 0.46, near));
            pen.turn('x', 90);
            lump(pen, food.body, eaten, 0.5, true);
        });
        scene.arm(side > 0, new Vector3f((float) (side * mix(1.05, 0.62, near)), -0.95F, -0.20F), new Vector3f(at).add((float) (side * 0.09), -0.13F, 0.05F));
    }

    /** Tea in its slim waisted glass, coffee in a small cup. The other hand keeps the saucer. */
    private static void glass(HandScene scene, Food food, Serving serving, BiteStyle style, MealCurve.Move move, double side, boolean carried) {
        double left = 1.0 - (double) move.taken() / style.bites();
        double down = (1.0 - move.raise()) * 0.75;
        double m = move.mouth();
        double near = carried ? move.raise() : 1.0;
        double size = mix(0.86, 1.0, near);
        Vector3f dish = carried ? new Vector3f((float) (0.58 * side), -0.43F, -0.92F).lerp(new Vector3f((float) (-0.12 * side), -0.40F, -0.86F), (float) near)
                : new Vector3f((float) (-0.12 * side), (float) (-0.40 - down), -0.86F);
        Vector3f stands = new Vector3f(dish).add(0.0F, 0.035F, 0.0F);
        Vector3f lips = new Vector3f((float) (side * 0.02), -0.28F, -0.58F);
        Vector3f place = new Vector3f(stands).lerp(lips, (float) m);
        place.y += (float) (Math.sin(Math.PI * m) * 0.06);
        double tip = m * (14.0 + 16.0 * (1.0 - left)) + 16.0 * Math.max(0.0, move.push());
        int tea = food.colors[0];
        scene.draw(pen -> {
            pen.keep().move(dish.x, dish.y, dish.z).turn('x', 14).scale(0.62 * size);
            if (serving != Serving.COPPER) {
                lump(pen, SAUCER, 0.0, 1.0, false);
                // The spoon waits on the saucer
                pen.move(side * 0.20, 0.10, 0.18).turn('y', side * 62).scale(0.42);
                spoon(pen);
            }
            pen.back().move(place.x, place.y, place.z).turn('x', 14.0 * (1.0 - m) + tip).scale(0.52 * size);
            if (serving == Serving.GLASS) {
                waisted(pen, tea, left);
            } else if (serving == Serving.COPPER) {
                copper(pen, tea, left);
            } else {
                cup(pen, tea, left, side);
            }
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
    }

    /** z runs from the tip to the end of the handle, y stays up as far as it can. */
    private static Matrix4f frame(Vector3f tip, Vector3f along) {
        Vector3f x = new Vector3f(0.0F, 1.0F, 0.0F).cross(along).normalize();
        Vector3f y = new Vector3f(along).cross(x).normalize();
        return new Matrix4f(x.x, x.y, x.z, 0.0F, y.x, y.y, y.z, 0.0F, along.x, along.y, along.z, 0.0F, tip.x, tip.y, tip.z, 1.0F);
    }

    // ---------------------------------------------------------------- things

    /** All columns that are left. both lets it swell to both sides, thick scales the height. */
    private static void lump(Pen pen, Lump lump, double eaten, double thick, boolean both) {
        if (lump == null) {
            return;
        }
        double half = lump.size / 2.0;
        for (int z = 0; z < lump.size; z++) {
            for (int x = 0; x < lump.size; x++) {
                double h = lump.height(x, z, eaten + 1e-6) * thick;
                if (h <= 0.0) {
                    continue;
                }
                double x0 = x - half;
                double z0 = z - half;
                int own = lump.color[z * lump.size + x];
                pen.color(own).face('u', x0, 0, z0, x0 + 1, h, z0 + 1);
                double low = both ? -h : 0.0;
                pen.face('d', x0, low, z0, x0 + 1, 0, z0 + 1);
                side(pen, lump, x, z - 1, 'n', eaten, thick, both, x0, z0, h, own);
                side(pen, lump, x, z + 1, 's', eaten, thick, both, x0, z0, h, own);
                side(pen, lump, x - 1, z, 'w', eaten, thick, both, x0, z0, h, own);
                side(pen, lump, x + 1, z, 'e', eaten, thick, both, x0, z0, h, own);
            }
        }
    }

    /** The part of a side that the column next to it does not hide, in steps of one with their own tone. */
    private static void side(Pen pen, Lump lump, int x, int z, char to, double eaten, double thick, boolean both, double x0, double z0, double h, int own) {
        double other = lump.height(x, z, eaten + 1e-6) * thick;
        for (double y = other; y < h - 1e-6; y = Math.min(h, Math.floor(y + 1.0 + 1e-6))) {
            double end = Math.min(h, Math.floor(y + 1.0 + 1e-6));
            pen.color(Lump.shade(own, 0.80 + 0.22 * Lump.chance(x, z, (int) (y * 2) + to)));
            pen.face(to, x0, y, z0, x0 + 1, end, z0 + 1);
            if (both) {
                pen.face(to, x0, -end, z0, x0 + 1, -y, z0 + 1);
            }
        }
        if (both && other <= 0.0) {
            pen.color(own);
        }
    }

    /** White glaze with a blue edge, turquoise leaves and coral tulips on the rim, an own pattern in the colors of old tiles. */
    private static int glaze(double angle, double r) {
        if (r > 0.92) {
            return COBALT;
        } else if (r < 0.70) {
            return r > 0.62 ? 0x6F8CC8 : WHITE;
        }
        double turn = (angle / (2 * Math.PI) + 1.0) % 1.0 * 8.0;
        double in = Math.abs(turn - Math.floor(turn) - 0.5);
        if (in < 0.14) {
            return r > 0.80 ? CORAL : TURQUOISE;
        }
        return in > 0.36 ? r < 0.82 ? COBALT : TURQUOISE : WHITE;
    }

    private static Lump plate(int size, double radius) {
        Lump plate = new Lump(size);
        for (int z = 0; z < size; z++) {
            for (int x = 0; x < size; x++) {
                double a = x + 0.5 - size / 2.0;
                double b = z + 0.5 - size / 2.0;
                double r = Math.hypot(a, b) / radius;
                if (r <= 1.0) {
                    plate.color[z * size + x] = 0xFF000000 | glaze(Math.atan2(b, a), r);
                    plate.top[z * size + x] = r > 0.86 ? 1.7 : r > 0.68 ? 1.2 : 0.6;
                    plate.gone[z * size + x] = 9.0;
                }
            }
        }
        return plate;
    }

    /** Only the wall, the inside is filled by what is in it. */
    private static Lump bowl() {
        Lump bowl = new Lump(18);
        for (int z = 0; z < 18; z++) {
            for (int x = 0; x < 18; x++) {
                double r = Math.hypot(x - 8.5, z - 8.5);
                if (r <= 9.0 && r > 7.2) {
                    double turn = (Math.atan2(z - 8.5, x - 8.5) / (2 * Math.PI) + 1.0) * 24.0;
                    bowl.color[z * 18 + x] = 0xFF000000 | (r < 8.2 ? COBALT : (int) turn % 4 == 0 ? CORAL : (int) turn % 4 == 2 ? TURQUOISE : WHITE);
                    bowl.top[z * 18 + x] = 6.5;
                    bowl.gone[z * 18 + x] = 9.0;
                }
            }
        }
        return bowl;
    }

    private static void bowl(Pen pen, Food food, Serving serving, double eaten, double level) {
        pen.color(WHITE).block(-4, -2, -4, 4, -1, 4);
        lump(pen, BOWL, 0.0, 1.0, false);
        // The ground, seen once the bowl gets empty
        pen.color(0xE6E2D6).block(-7.4, -1, -5.2, 7.4, 0.6, 5.2).block(-5.2, -1, -7.4, 5.2, 0.6, 7.4);
        if (eaten < 0.999) {
            pen.keep().move(0, (serving == Serving.FORK_BOWL ? 3.4 - 2.6 * eaten : level) / 16.0, 0).scale(1.06);
            lump(pen, food.body, serving == Serving.FORK_BOWL ? eaten * 0.8 : 0.0, 1.0, false);
            pen.back();
        }
    }

    private static void fork(Pen pen) {
        for (int i = 0; i < 4; i++) {
            pen.color(Lump.shade(STEEL, 1.06)).block(-1.75 + i, -0.25, -0.6, -1.25 + i, 0.25, 2.6);
        }
        pen.color(STEEL).block(-1.75, -0.3, 2.6, 1.75, 0.3, 3.8).block(-1.0, -0.3, 3.8, 1.0, 0.3, 4.8);
        handle(pen);
    }

    private static void spoon(Pen pen) {
        // A hollow: a ground and an edge around it
        pen.color(Lump.shade(STEEL, 0.80)).block(-1.3, -0.5, 0.1, 1.3, -0.2, 3.9);
        pen.color(Lump.shade(STEEL, 1.08)).block(-1.3, -0.5, -0.5, 1.3, 0.25, 0.1).block(-1.3, -0.5, 3.9, 1.3, 0.25, 4.5)
                .block(-1.9, -0.5, 0.1, -1.3, 0.25, 3.9).block(1.3, -0.5, 0.1, 1.9, 0.25, 3.9);
        handle(pen);
    }

    private static void handle(Pen pen) {
        pen.color(Lump.shade(STEEL, 0.92)).block(-0.45, -0.3, 4.5, 0.45, 0.3, 10.5);
        pen.color(STEEL).block(-0.75, -0.35, 10.5, 0.75, 0.35, 14.5);
    }

    private static void bread(Pen pen) {
        pen.color(CRUST).block(-2.2, 0, -1.6, 2.2, 0.7, 2.0).block(-2.2, 0.7, 1.4, 2.2, 2.0, 2.0);
        pen.color(CRUMB).block(-2.0, 0.7, -1.6, 2.0, 1.7, 1.4);
        pen.color(Lump.shade(CRUMB, 0.90)).block(-1.2, 1.7, -0.8, -0.2, 1.9, 0.2).block(0.6, 1.7, -0.2, 1.4, 1.9, 0.8);
    }

    /** What the fork or the spoon carries, in colors of the food. */
    private static void piece(Pen pen, int[] colors, int number, Serving serving) {
        boolean flat = serving == Serving.SPOON;
        double thick = flat ? 0.35 : 1.3;
        double base = flat ? -0.2 : serving == Serving.BREAD ? -0.1 : -0.9;
        for (int z = 0; z < 3; z++) {
            for (int x = 0; x < 3; x++) {
                int color = colors[(int) (Lump.chance(x + number * 3, z, 7) * 0.9999 * colors.length)];
                double top = base + thick + (flat ? 0.25 : 0.9) * Lump.chance(x, z + number, 8);
                pen.color(Lump.shade(color, 0.95 + 0.1 * Lump.chance(x, z, 9)));
                double x0 = (x - 1.5) * (flat ? 0.85 : 1.2);
                double z0 = (flat ? 0.3 : -0.8) + z * (flat ? 1.15 : 1.1);
                pen.block(x0, base, z0, x0 + (flat ? 0.85 : 1.2), top, z0 + (flat ? 1.15 : 1.1));
            }
        }
    }

    /** Narrow in the middle like a tulip. The tea is solid, of the glass only the edges are drawn. */
    private static void waisted(Pen pen, int tea, double left) {
        double[] radius = {1.7, 2.3, 2.6, 2.5, 2.1, 1.8, 1.9, 2.3, 2.7};
        double full = 1.0 + 6.4 * left;
        pen.color(0xDCE8EC).block(-1.7, 0, -1.7, 1.7, 0.6, 1.7);
        for (int y = 0; y < radius.length; y++) {
            double r = radius[y];
            double in = r * 0.62;
            double top = Math.min(y + 1.0, full);
            if (y > 0 && top > y) {
                // Lighter towards the brim, as tea in the light is
                pen.color(Lump.shade(tea, 0.78 + 0.07 * y));
                pen.block(-r + 0.15, y, -in, r - 0.15, top, in).block(-in, y, -r + 0.15, in, top, r - 0.15);
            }
            // The back of the glass is seen through its front, which only shows a glint
            double c = r * 0.72;
            pen.color(0xC9DDE4).face('s', -c, y, -r, c, y + 1.0, -r).face('e', -r, y, -c, -r, y + 1.0, c);
            pen.color(0xDCEBF0).face('w', r, y, -c, r, y + 1.0, c);
            if (y > 0) {
                // Closes the step to the layer below
                double wide = Math.max(r, radius[y - 1]);
                double slim = Math.min(r, radius[y - 1]) - 0.05;
                pen.color(0xBFD5DD).block(-c, y - 0.08, -wide, c, y + 0.08, -slim).block(-wide, y - 0.08, -c, -slim, y + 0.08, c).block(slim, y - 0.08, -c, wide, y + 0.08, c);
            }
            // The rounded corners
            pen.color(0xC4D9E1).face('s', -r, y, -c, -c, y + 1.0, -c).face('s', c, y, -c, r, y + 1.0, -c);
            pen.color(0xF4FBFD);
            for (int a = -1; a <= 1; a += 2) {
                pen.block(a * c - 0.14, y, r - 0.14, a * c + 0.14, y + 1.0, r + 0.14).block(a * r - 0.14, y, c - 0.14, a * r + 0.14, y + 1.0, c + 0.14)
                        .block(a * c - 0.14, y, -r - 0.14, a * c + 0.14, y + 1.0, -r).block(a * r - 0.14, y, -c - 0.14, a * r + 0.14, y + 1.0, -c + 0.14);
            }
            if (y > 5) {
                pen.block(-c + 0.7, y, r, -c + 1.2, y + 1.0, r + 0.1);
            }
        }
        // A thin line of gold around the brim
        pen.color(0xE8C35A).block(-1.9, 8.8, -2.7, 1.9, 9.15, -2.4).block(-1.9, 8.8, 2.4, 1.9, 9.15, 2.7)
                .block(-2.7, 8.8, -1.9, -2.4, 9.15, 1.9).block(2.4, 8.8, -1.9, 2.7, 9.15, 1.9);
    }

    /** The same glass seen from afar, its edges would only flicker. */
    private static void small(Pen pen, int tea, double left) {
        double[] radius = {1.9, 2.5, 2.8, 2.7, 2.2, 1.9, 2.0, 2.4, 2.9};
        double full = 1.0 + 6.4 * left;
        for (int y = 0; y < radius.length; y++) {
            boolean wet = y > 0 && y < full;
            double r = radius[y];
            double c = r * 0.62;
            pen.color(wet ? Lump.shade(tea, 0.80 + 0.06 * y) : 0xDCE8EC);
            pen.block(-r, y, -c, r, y + 1.0, c).block(-c, y, -r, c, y + 1.0, r);
            pen.color(0xF4FBFD).block(-c - 0.1, y, r - 0.2, -c + 0.6, y + 1.0, r + 0.1).block(c - 0.6, y, -r - 0.1, c + 0.1, y + 1.0, -r + 0.2);
        }
        pen.color(0xE8C35A).block(-2.9, 8.8, -1.9, 2.9, 9.1, 1.9).block(-1.9, 8.8, -2.9, 1.9, 9.1, 2.9);
        pen.color(left > 0.6 ? Lump.shade(tea, 1.25) : 0xC9DDE4).block(-2.3, 9.0, -1.5, 2.3, 9.15, 1.5).block(-1.5, 9.0, -2.3, 1.5, 9.15, 2.3);
    }

    /** A copper cup that gets wider to the top, with an engraved band. */
    private static void copper(Pen pen, int drink, double left) {
        double[] radius = {2.1, 2.2, 2.4, 2.6, 2.7, 2.9, 3.0, 3.2};
        for (int y = 0; y < radius.length; y++) {
            double r = radius[y];
            double c = r * 0.6;
            double in = r - 0.5;
            double top = y + 1.0;
            pen.color(y == 7 ? 0xF0BC8A : y == 4 ? 0x9A5630 : Lump.shade(COPPER, 0.90 + 0.03 * y));
            pen.block(-c, y, -r, c, top, -in).block(-c, y, in, c, top, r).block(-r, y, -c, -in, top, c).block(in, y, -c, r, top, c);
            pen.block(-in, y, -in, -c, top, -c).block(c, y, -in, in, top, -c).block(-in, y, c, -c, top, in).block(c, y, c, in, top, in);
        }
        pen.color(0x9A5630).block(-1.7, 0, -1.7, 1.7, 0.6, 1.7);
        double full = 1.0 + 6.0 * left;
        pen.color(drink).block(-2.0, full - 0.4, -2.0, 2.0, full, 2.0);
        if (left > 0.3) {
            // Foam
            pen.color(0xFFFFFF).block(-1.4, full, -0.9, -0.2, full + 0.3, 0.3).block(0.4, full, 0.2, 1.3, full + 0.3, 1.2).block(0.1, full, -1.5, 0.8, full + 0.2, -0.8);
        }
    }

    private static void cup(Pen pen, int coffee, double left, double side) {
        pen.color(WHITE).block(-1.8, 0, -1.8, 1.8, 0.8, 1.8);
        double full = 1.0 + 3.4 * left;
        pen.color(coffee).block(-2.4, 0.8, -2.4, 2.4, full, 2.4);
        for (int y = 0; y < 5; y++) {
            pen.color(y == 4 ? COBALT : y == 2 ? TURQUOISE : WHITE);
            pen.block(-2.8, 0.6 + y, -2.8, 2.8, 1.6 + y, -2.4).block(-2.8, 0.6 + y, 2.4, 2.8, 1.6 + y, 2.8)
                    .block(-2.8, 0.6 + y, -2.4, -2.4, 1.6 + y, 2.4).block(2.4, 0.6 + y, -2.4, 2.8, 1.6 + y, 2.4);
        }
        double a = side > 0 ? 2.8 : -4.6;
        pen.color(WHITE).block(a, 1.8, -0.4, a + 1.8, 2.5, 0.4).block(a, 4.0, -0.4, a + 1.8, 4.7, 0.4)
                .block(side > 0 ? 4.0 : -4.6, 2.5, -0.4, side > 0 ? 4.6 : -4.0, 4.0, 0.4);
    }
}
