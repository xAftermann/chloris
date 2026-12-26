/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Shows plates, forks, glasses and bread in the hands of players seen from outside, the own one too.
 * In: a posed model and who it belongs to. Out: arms that hold a dish, and the dish itself where the game would draw a flat picture.
 * INVARIANT: pose() runs before draw() for the same player, the drawing reads shoulders and head of the finished model.
 * INVARIANT: false means that nothing was changed and the game goes on as usual.
 * INVARIANT: only a look. It uses what every client knows anyway, so it works for players without the mod and on every server.
 */
package woldan.chloris.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import woldan.chloris.core.BiteStyle;
import woldan.chloris.core.ChlorisConfig;
import woldan.chloris.core.MealCurve;
import woldan.chloris.core.Mesh;
import woldan.chloris.core.Portion;
import woldan.chloris.core.Serving;
import woldan.chloris.core.TableArms;
import woldan.chloris.core.Tableware;
import woldan.chloris.platform.client.HandScene;
import woldan.chloris.platform.client.Pen;
import woldan.chloris.platform.client.UseLook;

public final class OutsideMeal {
    /** Further away it is the flat picture of the game again. */
    private static final double SIGHT = 48.0;
    /** Up to here every petal on a plate is drawn. */
    private static final double FINE = 12.0;
    /** The part of the tick the last pose was made for, the layer of old versions does not know it. */
    private static float moment;

    /** What one arm shows. style is null while it is only carried. */
    private record Shown(Portion food, BiteStyle style, MealCurve.Move move, double eaten, boolean carried) {
    }

    private OutsideMeal() {
    }

    private static double far(Player player) {
        Minecraft game = Minecraft.getInstance();
        return game.player == null ? Double.MAX_VALUE : player.distanceToSqr(game.player);
    }

    /** Whether this player holds dishes at all. Swimming, gliding and sleeping bodies need their arms for something else. */
    static boolean wanted(LivingEntity entity) {
        return entity instanceof Player player && ChlorisConfig.Eating.OUTSIDE.get() && ChlorisConfig.Eating.TABLE.get() && !player.isVisuallySwimming()
                && !player.isFallFlying() && !player.isSleeping() && !player.isAutoSpinAttack() && far(player) < SIGHT * SIGHT;
    }

    private static HumanoidArm used(LivingEntity entity) {
        return entity.getUsedItemHand() == InteractionHand.MAIN_HAND ? entity.getMainArm() : entity.getMainArm().getOpposite();
    }

    private static Shown shown(LivingEntity entity, HumanoidArm arm, BiteStyle style, float partial) {
        if (style != null && used(entity) == arm) {
            ItemStack stack = entity.getUseItem();
            Serving serving = MealTable.serving(stack, style);
            Portion food = serving == null ? null : MealTable.food(stack, serving);
            if (food == null || !food.known()) {
                return null;
            }
            MealCurve.Move move = MealCurve.move(serving, style, UseLook.progress(entity, stack, partial));
            return new Shown(food, style, move, (double) move.taken() / serving.bites(style), MealTable.carried(stack) != null);
        }
        // A bow or a spyglass wants both arms, a shield does not
        if (style == null && entity.isUsingItem() && !UseLook.kind(entity.getUseItem()).equals("BLOCK")) {
            return null;
        }
        ItemStack stack = arm == entity.getMainArm() ? entity.getMainHandItem() : entity.getOffhandItem();
        Serving serving = MealTable.carried(stack);
        Portion food = serving == null ? null : MealTable.food(stack, serving);
        return food == null || !food.known() ? null : new Shown(food, null, null, 0.0, true);
    }

    /** Whether the meal of the other arm needs this one, or its place. */
    private static boolean taken(LivingEntity entity, HumanoidArm arm, BiteStyle style) {
        Serving serving = style == null || used(entity) == arm ? null : MealTable.serving(entity.getUseItem(), style);
        return serving != null && serving != Serving.HAND;
    }

    // ---------------------------------------------------------------- the model

    private static double[] shoulder(ModelPart arm, double side) {
        // The arm stands beside the point it turns around
        double wide = side * Math.cos(arm.yRot) * Math.cos(arm.zRot);
        return new double[] {-arm.x + wide, -arm.y, arm.z + side * Math.sin(arm.yRot)};
    }

    private static TableArms.Body body(HumanoidModel<?> model) {
        // The shoulders of a resting arm, a turned one would move the target while it is on its way there
        return new TableArms.Body(new double[] {-model.rightArm.x + 1.0, -model.rightArm.y, model.rightArm.z},
                new double[] {-model.leftArm.x - 1.0, -model.leftArm.y, model.leftArm.z}, new double[] {-model.head.x, -model.head.y, model.head.z},
                -Math.toDegrees(model.head.yRot), -Math.toDegrees(model.head.xRot));
    }

    private static TableArms.Stance stance(HumanoidModel<?> model, LivingEntity entity, Shown shown, double side) {
        TableArms.Body body = body(model);
        Serving serving = shown.food.serving;
        if (serving == Serving.HAND) {
            ModelPart arm = side > 0 ? model.rightArm : model.leftArm;
            double[] fist = TableArms.hand(shoulder(arm, side), arm.xRot, arm.yRot, arm.zRot);
            return TableArms.fruit(shown.move == null ? new MealCurve.Move(0.0, 0.0, 0.0, 0, 0, 0.0) : shown.move, shown.eaten, side, body, fist);
        }
        boolean main = entity.getMainArm() == HumanoidArm.RIGHT == side > 0;
        double swing = main && entity.swingingArm != InteractionHand.OFF_HAND ? entity.getAttackAnim(moment) : 0.0;
        if (shown.style == null) {
            return TableArms.carried(serving, side, body, swing);
        }
        int all = serving.bites(shown.style);
        int bite = Math.min(all - 1, shown.move.loaded() ? shown.move.bites() - 1 : shown.move.bites());
        return TableArms.meal(serving, shown.move, serving.tool() ? (double) shown.move.bites() / all : shown.eaten, shown.carried, side, body, swing,
                serving.drink() ? new double[3] : shown.food.touch(bite, all, side < 0));
    }

    private static void lead(ModelPart arm, double[] shoulder, double[] hand, double weight) {
        double[] angles = TableArms.angles(shoulder, hand);
        float part = (float) Math.max(0.0, Math.min(1.0, weight));
        arm.xRot += ((float) angles[0] - arm.xRot) * part;
        arm.yRot += ((float) angles[1] - arm.yRot) * part;
        arm.zRot -= arm.zRot * part;
    }

    /** After the game has posed the model. style is null for players who do not eat. */
    static boolean pose(HumanoidModel<?> model, LivingEntity entity, BiteStyle style, float partial) {
        moment = partial;
        if (!wanted(entity)) {
            return false;
        }
        boolean eats = false;
        for (HumanoidArm arm : HumanoidArm.values()) {
            Shown shown = taken(entity, arm, style) ? null : shown(entity, arm, style, partial);
            if (shown == null || shown.style == null && shown.food.serving == Serving.HAND) {
                continue;
            }
            double side = arm == HumanoidArm.RIGHT ? 1.0 : -1.0;
            if (shown.style != null) {
                eats = true;
                model.head.xRot += (float) (shown.food.serving.drink() ? -0.16 * shown.move.mouth() : 0.05 * shown.move.push());
            }
            TableArms.Body body = body(model);
            TableArms.Stance stance = stance(model, entity, shown, side);
            lead(side > 0 ? model.rightArm : model.leftArm, side > 0 ? body.right() : body.left(), stance.eats(), stance.eating());
            lead(side > 0 ? model.leftArm : model.rightArm, side > 0 ? body.left() : body.right(), stance.holds(), stance.holding());
        }
        return eats;
    }

    // ---------------------------------------------------------------- the dish

    /** Instead of the item in one hand. True when the game must not draw it. */
    public static boolean draw(HandScene scene, PoseStack matrix, HumanoidModel<?> model, LivingEntity entity, HumanoidArm arm) {
        if (!wanted(entity)) {
            return false;
        }
        BiteStyle style = EatingEngine.eating(entity);
        if (taken(entity, arm, style)) {
            return true;
        }
        Shown shown = shown(entity, arm, style, moment);
        if (shown == null) {
            return false;
        }
        double side = arm == HumanoidArm.RIGHT ? 1.0 : -1.0;
        TableArms.Stance stance = stance(model, entity, shown, side);
        boolean fine = far((Player) entity) < FINE * FINE;
        // The model of the game hangs upside down
        matrix.pushPose();
        matrix.mulPose(Axis.ZP.rotationDegrees(180.0F));
        Serving serving = shown.food.serving;
        if (serving == Serving.HAND) {
            fruit(scene, shown, stance, side);
        } else if (serving.drink()) {
            glass(scene, shown, stance, body(model), side, fine);
        } else {
            dish(scene, shown, stance, side, fine);
        }
        matrix.popPose();
        return true;
    }

    private static Pen at(Pen pen, double[] place) {
        return pen.move(place[0] / 16.0, place[1] / 16.0, place[2] / 16.0);
    }

    private static void fruit(HandScene scene, Shown shown, TableArms.Stance stance, double side) {
        double raise = shown.move == null ? 0.0 : Math.max(0.0, Math.min(1.0, shown.move.raise()));
        double push = shown.move == null ? 0.0 : shown.move.push();
        Mesh body = shown.food.held(shown.eaten, false);
        // In the hand it shows its side like every item, at the mouth its face
        scene.draw(pen -> at(pen, stance.thing()).turn('y', side * (-80.0 + 62.0 * raise)).turn('x', -12.0 + 8.0 * push).scale(TableArms.HELD).turn('x', 90).draw(body));
    }

    private static void dish(HandScene scene, Shown shown, TableArms.Stance stance, double side, boolean fine) {
        Portion food = shown.food;
        Serving serving = food.serving;
        double size = TableArms.size(serving);
        double eaten = shown.move == null ? 0.0 : (double) shown.move.bites() / serving.bites(shown.style);
        Mesh piece = shown.move != null && shown.move.loaded() ? food.bite(shown.move.taken()) : Mesh.NOTHING;
        Matrix4f place = MealScene.frame(vector(stance.thing()).div(16.0F), vector(stance.along()));
        Mesh ware = fine ? MealScene.ware(food, Tableware.TABLE) : Mesh.NOTHING;
        Mesh meal = fine ? food.served(eaten, false, side < 0) : food.far(eaten, false);
        scene.draw(pen -> {
            at(pen.keep(), stance.dish()).scale(size).draw(ware).draw(meal).back();
            pen.apply(place).scale(TableArms.TOOL);
            if (serving.bread()) {
                pen.move(0, -0.03, 0.10).draw(Tableware.slice()).move(0, 0.055, -0.07).draw(piece);
            } else if (serving == Serving.SPOON) {
                pen.draw(Tableware.spoon()).move(0, 0.005, 0.10).draw(piece);
            } else {
                pen.draw(Tableware.fork()).move(0, 0.0, 0.03).draw(piece);
            }
        });
    }

    private static void glass(HandScene scene, Shown shown, TableArms.Stance stance, TableArms.Body body, double side, boolean fine) {
        Portion food = shown.food;
        Serving serving = food.serving;
        double size = TableArms.size(serving);
        double mouth = shown.move == null ? 0.0 : shown.move.mouth();
        Consumer<Pen> stand = pen -> at(pen, stance.thing()).turn('y', body.yaw() * mouth).turn('x', body.pitch() * mouth + stance.tip()).scale(size);
        boolean through = fine && serving == Serving.GLASS && scene.seeThrough();
        scene.draw(pen -> {
            if (serving != Serving.COPPER) {
                at(pen.keep(), stance.dish()).scale(size).draw(Tableware.saucer(Tableware.TABLE));
                if (fine) {
                    pen.draw(Tableware.sweet(serving, side > 0));
                }
                pen.back();
            }
            stand.accept(pen);
            MealScene.drink(pen, food, 1.0 - shown.eaten, side, fine ? Tableware.TABLE : Tableware.FAR, !through);
        });
        if (through) {
            scene.clear(pen -> {
                stand.accept(pen);
                pen.toEye().draw(Tableware.glass(true, Tableware.TABLE));
            });
        }
    }

    private static Vector3f vector(double[] from) {
        return new Vector3f((float) from[0], (float) from[1], (float) from[2]);
    }
}
