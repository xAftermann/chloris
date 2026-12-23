/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Lets a worm that a player dropped dig itself in.
 * In: the tick of every item on the ground. Out: a call, WormSoil looks at the rest.
 * INVARIANT: the check for other items is one comparison every ten ticks.
 */
package woldan.chloris.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import woldan.chloris.world.WormSoil;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void chloris$worm(CallbackInfo info) {
        ItemEntity item = (ItemEntity) (Object) this;
        if (item.tickCount % 10 == 0 && item.isAlive() && item.level() instanceof ServerLevel level) {
            WormSoil.dropped(level, item);
        }
    }
}
