/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Replaces how the hand of the own player moves while eating and drinking.
 * In: the matrix the game is about to turn. Out: the same matrix, turned by client/EatingHand.
 * INVARIANT: only the turn is replaced, item, light and time stay those of the game.
 */
package woldan.chloris.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.entity.HumanoidArm;
//? if >=1.20.5
import net.minecraft.world.entity.player.Player;
//? end
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import woldan.chloris.client.EatingHand;

@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
    @Inject(method = "applyEatTransform", at = @At("HEAD"), cancellable = true)
    //? if >=1.20.5
    private void chloris$eat(PoseStack matrix, float partial, HumanoidArm arm, ItemStack stack, Player player, CallbackInfo info) {
    //? else
    //~ private void chloris$eat(PoseStack matrix, float partial, HumanoidArm arm, ItemStack stack, CallbackInfo info) {
    //? end
        if (EatingHand.hold(matrix, partial, arm, stack)) {
            info.cancel();
        }
    }
}
