/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Lifts the arm of players who eat or drink, which the game does not do.
 * In: a posed model. Out: the same model with one arm at the mouth.
 * INVARIANT: runs after the pose of the game, other mods that pose the arm later still win.
 * INVARIANT: since 1.21.2 the model knows only a state, the player is found again by the number in it.
 */
package woldan.chloris.mixin.client;

import net.minecraft.client.model.HumanoidModel;
//? if >=1.21.9
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
//? elif >=1.21.2
//~ import net.minecraft.client.renderer.entity.state.PlayerRenderState;
//? end
//? if >=1.21.2
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
//? end
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import woldan.chloris.client.EatingHand;

@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin {
    //? if >=1.21.2
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
    private void chloris$eat(HumanoidRenderState state, CallbackInfo info) {
        //? if >=1.21.9
        if (state instanceof AvatarRenderState player && Minecraft.getInstance().level != null
        //? else
        //~ if (state instanceof PlayerRenderState player && Minecraft.getInstance().level != null
        //? end
                && Minecraft.getInstance().level.getEntity(player.id) instanceof LivingEntity entity) {
            EatingHand.arm((HumanoidModel<?>) (Object) this, entity, Math.min(1.0F, Math.max(0.0F, state.ageInTicks - entity.tickCount)));
        }
    }
    //? else
    //~ @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    //~ private void chloris$eat(LivingEntity entity, float walk, float speed, float age, float yaw, float pitch, CallbackInfo info) {
    //~     // The hand of the own player is posed at age 0, it is moved elsewhere
    //~     if (age <= 0.0F) {
    //~         return;
    //~     }
    //~     HumanoidModel<?> model = (HumanoidModel<?>) (Object) this;
    //~     EatingHand.arm(model, entity, Math.min(1.0F, Math.max(0.0F, age - entity.tickCount)));
    //~     model.hat.copyFrom(model.head);
    //~ }
    //? end
}
