/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Tells WormSoil about blocks that a player broke and may take.
 * In: the drops of a broken block. Out: worms, a richer harvest, truffles.
 * INVARIANT: after the drops of the game, which stay as they are. Creative mode never gets here.
 */
package woldan.chloris.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import woldan.chloris.world.WormSoil;

@Mixin(Block.class)
public abstract class BlockMixin {
    @Inject(method = "playerDestroy", at = @At("TAIL"))
    private void chloris$broken(Level level, Player player, BlockPos pos, BlockState state, BlockEntity entity, ItemStack tool, CallbackInfo info) {
        if (level instanceof ServerLevel server) {
            WormSoil.broken(server, player, pos, state, entity, tool);
        }
    }
}
