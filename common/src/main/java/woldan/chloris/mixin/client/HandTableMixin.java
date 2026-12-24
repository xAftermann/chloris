/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Puts the table of client/MealTable where the game draws the hands of the own player.
 * In: the hand the game is about to draw. Out: the table instead, or nothing changed.
 * INVARIANT: goes in early (priority 900), so that Iris decides first whether this hand belongs to its current pass.
 */
package woldan.chloris.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
//? if >=1.21.9
import net.minecraft.client.renderer.SubmitNodeCollector;
//? else
//~ import net.minecraft.client.renderer.MultiBufferSource;
//? end
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import woldan.chloris.client.MealTable;
import woldan.chloris.platform.client.HandScene;

@Mixin(value = ItemInHandRenderer.class, priority = 900)
public abstract class HandTableMixin implements HandScene.Arms {
    @Override
    @Invoker("renderPlayerArm")
    //? if >=1.21.9
    public abstract void chloris$arm(PoseStack matrix, SubmitNodeCollector out, int light, float equip, float swing, HumanoidArm arm);
    //? else
    //~ public abstract void chloris$arm(PoseStack matrix, MultiBufferSource out, int light, float equip, float swing, HumanoidArm arm);
    //? end

    @Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
    private void chloris$table(AbstractClientPlayer player, float partial, float pitch, InteractionHand hand, float swing, ItemStack stack,
            //? if >=1.21.9
            float equip, PoseStack matrix, SubmitNodeCollector out, int light, CallbackInfo info) {
            //? else
            //~ float equip, PoseStack matrix, MultiBufferSource out, int light, CallbackInfo info) {
            //? end
        if (MealTable.draw(new HandScene(matrix, out, light, this), player, partial, hand, stack, equip, swing)) {
            info.cancel();
        }
    }
}
