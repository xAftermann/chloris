/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Puts the dishes of client/OutsideMeal where the game draws the items in the hands of a player.
 * In: the item the game is about to draw on a posed model. Out: a dish instead, or nothing changed.
 * INVARIANT: since 1.21.2 the layer knows only a state, the player is found again by the number in it.
 */
package woldan.chloris.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
//? if >=1.21.9
import net.minecraft.client.renderer.SubmitNodeCollector;
//? else
//~ import net.minecraft.client.renderer.MultiBufferSource;
//? end
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
//? if >=1.21.2
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
//? end
//? if >=1.21.9
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
//? elif >=1.21.2
//~ import net.minecraft.client.renderer.entity.state.PlayerRenderState;
//? end
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
//? if <1.21.2
//~ import net.minecraft.world.item.ItemDisplayContext;
//? end
//? if >=1.21.11
import net.minecraft.world.item.ItemStack;
//? elif <1.21.2
//~ import net.minecraft.world.item.ItemStack;
//? end
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import woldan.chloris.client.OutsideMeal;
import woldan.chloris.platform.client.HandScene;

@Mixin(ItemInHandLayer.class)
public abstract class ItemInHandLayerMixin {
    //? if >=1.21.11
    @Inject(method = "submitArmWithItem", at = @At("HEAD"), cancellable = true)
    private void chloris$dish(ArmedEntityRenderState state, ItemStackRenderState item, ItemStack stack, HumanoidArm arm, PoseStack matrix,
            SubmitNodeCollector out, int light, CallbackInfo info) {
    //? elif >=1.21.9
    //~ @Inject(method = "submitArmWithItem", at = @At("HEAD"), cancellable = true)
    //~ private void chloris$dish(ArmedEntityRenderState state, ItemStackRenderState item, HumanoidArm arm, PoseStack matrix,
    //~         SubmitNodeCollector out, int light, CallbackInfo info) {
    //? elif >=1.21.2
    //~ @Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
    //~ private void chloris$dish(ArmedEntityRenderState state, ItemStackRenderState item, HumanoidArm arm, PoseStack matrix,
    //~         MultiBufferSource out, int light, CallbackInfo info) {
    //? else
    //~ @Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
    //~ private void chloris$dish(LivingEntity entity, ItemStack stack, ItemDisplayContext place, HumanoidArm arm, PoseStack matrix,
    //~         MultiBufferSource out, int light, CallbackInfo info) {
    //? end
        //? if >=1.21.9
        LivingEntity entity = state instanceof AvatarRenderState player && Minecraft.getInstance().level != null
                && Minecraft.getInstance().level.getEntity(player.id) instanceof LivingEntity living ? living : null;
        //? elif >=1.21.2
        //~ LivingEntity entity = state instanceof PlayerRenderState player && Minecraft.getInstance().level != null
        //~         && Minecraft.getInstance().level.getEntity(player.id) instanceof LivingEntity living ? living : null;
        //? end
        if (entity != null && ((RenderLayer<?, ?>) (Object) this).getParentModel() instanceof HumanoidModel<?> model
                && OutsideMeal.draw(new HandScene(matrix, out, light, null), matrix, model, entity, arm)) {
            info.cancel();
        }
    }
}
