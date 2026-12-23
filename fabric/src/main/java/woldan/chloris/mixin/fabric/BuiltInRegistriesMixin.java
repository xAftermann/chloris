/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Starts Chloris at the last moment the registries are open.
 * In: the game, which has just locked the list of registries and goes on to each of them. Out: ChlorisFabric.beforeLock.
 * INVARIANT: not earlier, the list of registries cannot be read before it is locked.
 */
package woldan.chloris.mixin.fabric;

import net.minecraft.core.registries.BuiltInRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import woldan.chloris.fabric.ChlorisFabric;

@Mixin(BuiltInRegistries.class)
abstract class BuiltInRegistriesMixin {
    @Inject(method = "freeze", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/Registry;freeze()Lnet/minecraft/core/Registry;",
            ordinal = 0, shift = At.Shift.AFTER))
    private static void chloris$beforeLock(CallbackInfo ci) {
        ChlorisFabric.beforeLock();
    }
}
