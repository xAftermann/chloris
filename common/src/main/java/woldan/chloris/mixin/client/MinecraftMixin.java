/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The heartbeat of the client part.
 * In: the end of every client tick. Out: calls to client/EatingEngine, client/KitchenHint and client/UpdateNotice.
 * INVARIANT: the same place on every loader, so no loader event is needed.
 */
package woldan.chloris.mixin.client;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import woldan.chloris.client.EatingEngine;
import woldan.chloris.client.KitchenHint;
import woldan.chloris.client.UpdateNotice;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void chloris$tick(CallbackInfo info) {
        EatingEngine.tick((Minecraft) (Object) this);
        KitchenHint.tick((Minecraft) (Object) this);
        UpdateNotice.tick((Minecraft) (Object) this);
    }
}
