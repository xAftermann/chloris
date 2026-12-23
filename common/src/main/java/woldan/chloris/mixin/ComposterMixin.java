/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Worms in the finished compost.
 * In: a full composter that somebody empties by hand. Out: one or two worms on top.
 * INVARIANT: hoppers take another way, so a machine does not breed worms.
 */
package woldan.chloris.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import woldan.chloris.world.WormSoil;

@Mixin(ComposterBlock.class)
public abstract class ComposterMixin {
    @Inject(method = "extractProduce", at = @At("RETURN"))
    private static void chloris$worms(Entity entity, BlockState state, Level level, BlockPos pos, CallbackInfoReturnable<BlockState> info) {
        if (level instanceof ServerLevel server) {
            WormSoil.composted(server, pos);
        }
    }
}
