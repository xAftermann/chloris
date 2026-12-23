/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Hydrangeas take the color of their soil: acidic soil makes them blue, alkaline soil pink.
 * In: random ticks and the blocks around the roots. Out: now and then another color of hydrangea.
 * INVARIANT: without acidic or alkaline blocks near, or with as many of both, the color stays.
 */
package woldan.chloris.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import woldan.chloris.core.Flora;
import woldan.chloris.core.PlantRules;
import woldan.chloris.platform.PlantBlock;
import woldan.chloris.registry.ChlorisBlocks;
import woldan.chloris.registry.ChlorisTags;

public final class HydrangeaBlock extends PlantBlock {
    private static final VoxelShape SHAPE = box(2, 0, 2, 14, 14, 14);

    public HydrangeaBlock(Flora flora, Properties properties) {
        super(flora, properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextInt(3) != 0) {
            return;
        }
        int acidic = 0;
        int alkaline = 0;
        for (BlockPos near : BlockPos.betweenClosed(pos.offset(-1, -2, -1), pos.offset(1, -1, 1))) {
            BlockState ground = level.getBlockState(near);
            acidic += ground.is(ChlorisTags.ACIDIC_SOIL) ? 1 : 0;
            alkaline += ground.is(ChlorisTags.ALKALINE_SOIL) ? 1 : 0;
        }
        int change = PlantRules.hydrangea(acidic, alkaline);
        if (change != 0) {
            BlockState next = ChlorisBlocks.of(change > 0 ? Flora.BLUE_HYDRANGEA : Flora.PINK_HYDRANGEA).defaultBlockState();
            if (!state.is(next.getBlock())) {
                level.setBlock(pos, next, 2);
            }
        }
    }
}
