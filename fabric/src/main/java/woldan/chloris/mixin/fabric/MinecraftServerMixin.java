/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Puts the wild plants into the biomes of a world.
 * In: a server with its data and tags, before it makes a chunk. Out: FabricBiomes.
 */
package woldan.chloris.mixin.fabric;

import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import woldan.chloris.fabric.FabricBiomes;

@Mixin(MinecraftServer.class)
abstract class MinecraftServerMixin {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void chloris$biomes(CallbackInfo ci) {
        FabricBiomes.plant(((MinecraftServer) (Object) this).registryAccess());
    }
}
