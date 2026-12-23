/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Everything about a crop that is written differently from one version of the game to the next.
 * In: the calls of the game. Out: the hooks touched and brushed.
 * INVARIANT: a real CropBlock, so bees, villagers, farmland and farming mods treat it like wheat.
 * INVARIANT: four steps of growth, never the eight of wheat.
 */
package woldan.chloris.platform;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if >=1.20.5 && <1.21.2
//~ import net.minecraft.world.ItemInteractionResult;
//? end
import net.minecraft.world.entity.Entity;
//? if >=1.21.5
import net.minecraft.world.entity.InsideBlockEffectApplier;
//? end
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import woldan.chloris.core.Crop;

public abstract class CropBase extends CropBlock {
    public static final IntegerProperty STEP = BlockStateProperties.AGE_3;

    protected CropBase(Properties properties) {
        super(properties);
    }

    /** A click with whatever is in the hand, also nothing. True when the plant did something with it. */
    protected boolean touched(BlockState state, Level level, BlockPos pos, Player player) {
        return false;
    }

    /** Something is inside of the plant, called every tick on both sides. */
    protected void brushed(BlockState state, Level level, BlockPos pos, Entity entity) {
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STEP);
    }

    @Override
    protected IntegerProperty getAgeProperty() {
        return STEP;
    }

    @Override
    public int getMaxAge() {
        return Crop.OLDEST;
    }

    @Override
    protected int getBonemealAgeIncrease(Level level) {
        return 1;
    }

    //? if >=1.21.9
    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean precise) {
        super.entityInside(state, level, pos, entity, effects, precise);
    //? elif >=1.21.5
    //~ @Override
    //~ public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects) {
    //~     super.entityInside(state, level, pos, entity, effects);
    //? else
    //~ @Override
    //~ public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
    //~     super.entityInside(state, level, pos, entity);
    //? end
        brushed(state, level, pos, entity);
    }

    //? if >=1.21.2
    @Override
    public InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        return touched(state, level, pos, player) ? InteractionResult.SUCCESS : super.useItemOn(stack, state, level, pos, player, hand, hit);
    }
    //? elif >=1.20.5
    //~ @Override
    //~ public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
    //~         InteractionHand hand, BlockHitResult hit) {
    //~     return touched(state, level, pos, player) ? ItemInteractionResult.sidedSuccess(level.isClientSide())
    //~             : super.useItemOn(stack, state, level, pos, player, hand, hit);
    //~ }
    //? else
    //~ @Override
    //~ public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
    //~     return touched(state, level, pos, player) ? InteractionResult.sidedSuccess(level.isClientSide())
    //~             : super.use(state, level, pos, player, hand, hit);
    //~ }
    //? end
}
