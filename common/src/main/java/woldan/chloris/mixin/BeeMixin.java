/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Bees breed the flowers of Chloris too.
 * In: a bee that has just filled up on nectar. Out: the same visit a butterfly makes.
 * INVARIANT: only while the bee lives in the world. Loading a bee from disk sets the same value.
 */
package woldan.chloris.mixin;

import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import woldan.chloris.world.PollinationWork;
//? if >=1.21.11
import net.minecraft.world.entity.animal.bee.Bee;
//? else
//~ import net.minecraft.world.entity.animal.Bee;
//? end

@Mixin(Bee.class)
public abstract class BeeMixin {
    @Inject(method = "setHasNectar", at = @At("TAIL"))
    private void chloris$visit(boolean nectar, CallbackInfo info) {
        Bee bee = (Bee) (Object) this;
        if (nectar && bee.tickCount > 0 && bee.level() instanceof ServerLevel level && bee.getSavedFlowerPos() != null
                && level.isLoaded(bee.getSavedFlowerPos())) {
            PollinationWork.visit(level, bee.getSavedFlowerPos(), bee.getRandom());
        }
    }
}
