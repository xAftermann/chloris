/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Gives ChlorisWorld its tick.
 * In: the end of every tick of a world. Out: one call.
 * INVARIANT: at the end, when the game no longer walks over its own lists.
 */
package woldan.chloris.mixin;

import java.util.function.BooleanSupplier;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import woldan.chloris.world.ChlorisWorld;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void chloris$tick(BooleanSupplier time, CallbackInfo info) {
        ChlorisWorld.tick((ServerLevel) (Object) this);
    }
}
