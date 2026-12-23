/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Farmland with worms dries out much slower.
 * In: the random tick of farmland. Out: the tick is left out most of the time.
 * INVARIANT: common farmland is not touched.
 */
package woldan.chloris.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import woldan.chloris.world.WormSoil;

@Mixin(FarmBlock.class)
public abstract class FarmBlockMixin {
    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
    private void chloris$holdWater(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo info) {
        if (WormSoil.holdsWater(level, pos, random)) {
            info.cancel();
        }
    }
}
