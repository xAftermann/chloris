/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Hands the textures, sounds, texts, recipes and world data in the jar to the game, as a pack that is always on.
 * In: the game looking for its own packs, once for each side. Out: one more pack, of FabricPack.
 * INVARIANT: stays out as soon as the resource loader of Fabric API is there, Sodium brings that part along on its own.
 */
package woldan.chloris.mixin.fabric;

import java.util.function.Consumer;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.BuiltInPackSource;
import net.minecraft.server.packs.repository.Pack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import woldan.chloris.fabric.FabricPack;

@Mixin(BuiltInPackSource.class)
abstract class BuiltInPackSourceMixin {
    @Shadow
    @Final
    private PackType packType;

    @Inject(method = "loadPacks", at = @At("TAIL"))
    private void chloris$pack(Consumer<Pack> out, CallbackInfo ci) {
        if (FabricPack.needed()) {
            out.accept(FabricPack.of(packType));
        }
    }
}
