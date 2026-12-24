/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * A block of the kitchen that turns its front to the one who puts it down.
 * In: the direction of a player. Out: the state with that direction.
 * INVARIANT: the front of every model looks to the north, tools/kitchenart.py turns it.
 */
package woldan.chloris.block;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import woldan.chloris.platform.HandBlock;

public abstract class KitchenBlock extends HandBlock {
    protected KitchenBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BlockStateProperties.HORIZONTAL_FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(BlockStateProperties.HORIZONTAL_FACING, rotation.rotate(state.getValue(BlockStateProperties.HORIZONTAL_FACING)));
    }

    /** Uses up what is in the hand and gives something back for it. In creative mode nothing changes hands but the gift is still there. */
    static void swap(Player player, ItemStack stack, ItemStack gift, boolean always) {
        PlantEffects.take(player, stack);
        if (always || !player.getAbilities().instabuild) {
            PlantEffects.give(player, gift);
        }
    }
}
