/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Lavender, first short and green, then with long fragrant spikes.
 * In: random ticks and bone meal. Out: AGE 0 or 1, only the grown plant smells and drops a second flower.
 * INVARIANT: a grown plant gets no random ticks any more.
 */
package woldan.chloris.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import woldan.chloris.core.Flora;
import woldan.chloris.platform.PlantBlock;

public final class LavenderBlock extends PlantBlock {
    public static final IntegerProperty AGE = BlockStateProperties.AGE_1;
    private static final VoxelShape YOUNG = box(4, 0, 4, 12, 8, 12);
    private static final VoxelShape GROWN = box(3, 0, 3, 13, 15, 13);

    public LavenderBlock(Flora flora, Properties properties) {
        super(flora, properties);
        registerDefaultState(defaultBlockState().setValue(AGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(AGE) == 0 ? YOUNG : GROWN;
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return state.getValue(AGE) == 0;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(AGE) == 0 && random.nextInt(4) == 0 && level.getRawBrightness(pos, 0) >= 9) {
            grow(state, level, pos, random);
        }
    }

    @Override
    protected boolean canGrow(BlockState state) {
        return state.getValue(AGE) == 0;
    }

    @Override
    protected void grow(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.setBlock(pos, state.setValue(AGE, 1), 2);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(AGE) == 1 && random.nextInt(30) == 0) {
            PlantEffects.drift(level, pos, random, 0xC9A7F0, 0.7);
        }
    }
}
