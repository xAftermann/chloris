/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Leaves out the regular crumbs and munching of the game where Chloris has its own.
 * In: the call that throws crumbs and plays the sound. Out: nothing when client/EatingEngine takes over.
 * INVARIANT: only on the client. The server still tells the other players what they always heard.
 */
package woldan.chloris.mixin.client;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
//? if >=1.21.2
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.component.Consumable;
//? end
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import woldan.chloris.client.EatingEngine;

//? if >=1.21.2
@Mixin(Consumable.class)
//? else
//~ @Mixin(LivingEntity.class)
//? end
public abstract class EatingEffectsMixin {
    //? if >=1.21.2
    @Inject(method = "emitParticlesAndSounds", at = @At("HEAD"), cancellable = true)
    private void chloris$munch(RandomSource random, LivingEntity entity, ItemStack stack, int count, CallbackInfo info) {
        if (EatingEngine.replaces(entity, stack, count)) {
            info.cancel();
        }
    }
    //? else
    //~ @Inject(method = "triggerItemUseEffects", at = @At("HEAD"), cancellable = true)
    //~ private void chloris$munch(ItemStack stack, int count, CallbackInfo info) {
    //~     if (EatingEngine.replaces((LivingEntity) (Object) this, stack, count)) {
    //~         info.cancel();
    //~     }
    //~ }
    //? end
}
