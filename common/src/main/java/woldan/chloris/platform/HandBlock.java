/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * A common block that reacts to a click, with whatever is in the hand.
 * In: the click. Out: the hook touched, true when the block did something with it.
 * INVARIANT: touched runs on both sides, changes to the world belong behind a check for ServerLevel.
 */
package woldan.chloris.platform;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
//? if >=1.20.5 && <1.21.2
//~ import net.minecraft.world.ItemInteractionResult;
//? end

public abstract class HandBlock extends Block {
    protected HandBlock(Properties properties) {
        super(properties);
    }

    protected abstract boolean touched(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack);

    //? if >=1.21.2
    @Override
    public InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        return touched(state, level, pos, player, hand, stack) ? InteractionResult.SUCCESS
                : super.useItemOn(stack, state, level, pos, player, hand, hit);
    }
    //? elif >=1.20.5
    //~ @Override
    //~ public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
    //~         InteractionHand hand, BlockHitResult hit) {
    //~     return touched(state, level, pos, player, hand, stack) ? ItemInteractionResult.sidedSuccess(level.isClientSide())
    //~             : super.useItemOn(stack, state, level, pos, player, hand, hit);
    //~ }
    //? else
    //~ @Override
    //~ public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
    //~         BlockHitResult hit) {
    //~     return touched(state, level, pos, player, hand, player.getItemInHand(hand))
    //~             ? InteractionResult.sidedSuccess(level.isClientSide()) : super.use(state, level, pos, player, hand, hit);
    //~ }
    //? end
}
