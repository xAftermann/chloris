/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Turns a pose of core/EatingCurve into movements of the hand, the arm and the view.
 * In: who eats and how much of the tick has passed. Out: changed matrices and model parts.
 * INVARIANT: the hand stays in the depth range of the game, only the matrix it is drawn with changes. Shaders see a normal hand.
 * INVARIANT: false or nothing means that the movement of the game is used.
 */
package woldan.chloris.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import woldan.chloris.core.BiteStyle;
import woldan.chloris.core.ChlorisConfig;
import woldan.chloris.core.EatingCurve;
import woldan.chloris.platform.client.UseLook;

public final class EatingHand {
    /** Where the game puts an item into the view: right, up and forward. */
    private static final double SIDE = 0.56;
    private static final double UP = -0.52;
    private static final double FORWARD = -0.72;

    private EatingHand() {
    }

    private static EatingCurve.Pose pose(LivingEntity entity, BiteStyle style, float partial) {
        return EatingCurve.pose(style, UseLook.progress(entity, entity.getUseItem(), partial), ChlorisConfig.Eating.INTENSITY.get());
    }

    /** First person. The game moves to the place of the hand after this, so turns happen around that place. */
    public static boolean hold(PoseStack matrix, float partial, HumanoidArm arm, ItemStack stack) {
        Player player = Minecraft.getInstance().player;
        BiteStyle style = player == null || !player.isUsingItem() ? null : EatingEngine.style(stack);
        if (style == null) {
            return false;
        }
        EatingCurve.Pose pose = pose(player, style, partial);
        double side = arm == HumanoidArm.RIGHT ? 1.0 : -1.0;
        double raise = pose.raise();
        // Solid food turns its flat side to the mouth, cups and bowls stay upright in front of it
        double toSide = style.liquid() ? 0.02 : 0.10;
        double toUp = style.liquid() ? -0.36 : -0.33;
        double toFront = style.liquid() ? -0.60 : -0.58;
        matrix.translate(side * (SIDE + (toSide - SIDE) * raise + pose.x()), UP + (toUp - UP) * raise + pose.y(),
                FORWARD + (toFront - FORWARD) * raise + pose.z());
        matrix.mulPose(Axis.YP.rotationDegrees((float) (side * (raise * (style.liquid() ? 62.0 : 78.0) + pose.yaw()))));
        // After the turn the front of the item looks to the side, so tipping it towards the face is a roll
        matrix.mulPose(Axis.ZP.rotationDegrees((float) (side * (raise * (style.liquid() ? -8.0 : 14.0) + pose.pitch()))));
        matrix.mulPose(Axis.XP.rotationDegrees((float) (raise * 8.0 + pose.roll())));
        float left = (float) pose.scale();
        matrix.scale(left, left, left);
        matrix.translate(-side * SIDE, -UP, -FORWARD);
        return true;
    }

    /** Third person, after the game has posed the model. */
    public static void arm(HumanoidModel<?> model, LivingEntity entity, float partial) {
        if (!ChlorisConfig.Eating.THIRD_PERSON.get()) {
            return;
        }
        BiteStyle style = EatingEngine.eating(entity);
        if (OutsideMeal.pose(model, entity, style, partial) || style == null) {
            return;
        }
        EatingCurve.Pose pose = pose(entity, style, partial);
        boolean right = (entity.getUsedItemHand() == InteractionHand.MAIN_HAND) == (entity.getMainArm() == HumanoidArm.RIGHT);
        ModelPart arm = right ? model.rightArm : model.leftArm;
        float side = right ? 1.0F : -1.0F;
        float raise = (float) pose.raise();
        float tip = (float) Math.toRadians(pose.pitch());
        // The arm follows the head, so the food meets the mouth wherever the player looks
        float up = model.head.xRot + (style.liquid() ? -1.42F : -1.34F) - tip * (style.liquid() ? 0.25F : 0.55F);
        arm.xRot += (up - arm.xRot) * raise;
        arm.yRot += (model.head.yRot - side * 0.52F + side * (float) Math.toRadians(pose.yaw()) - arm.yRot) * raise;
        arm.zRot += (side * (float) Math.toRadians(pose.roll()) * 0.5F - arm.zRot) * raise;
        model.head.xRot += style.liquid() ? -tip * 0.28F : tip * 0.30F;
    }

    /** A very small nod of the view. Off together with view bobbing and with the distortion slider of the game at 0. */
    public static void nod(PoseStack matrix, float partial) {
        double strength = ChlorisConfig.Eating.CAMERA_NUDGE.get();
        Minecraft game = Minecraft.getInstance();
        if (strength <= 0.0 || game.player == null || !game.options.getCameraType().isFirstPerson() || game.options.screenEffectScale().get() <= 0.0) {
            return;
        }
        BiteStyle style = EatingEngine.eating(game.player);
        if (style != null) {
            matrix.mulPose(Axis.XP.rotationDegrees((float) (pose(game.player, style, partial).nudge() * strength)));
        }
    }
}
