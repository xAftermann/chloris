/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * A plant of two blocks such as the foxglove and the heliconia.
 * In: its line in Flora. Out: a lower and an upper half, bone meal makes it drop another one like all tall flowers.
 * INVARIANT: only the lower half asks for soil, the upper one only for its lower half.
 */
package woldan.chloris.block;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TallFlowerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import woldan.chloris.core.Flora;
import woldan.chloris.platform.PlantBlock;

public class TallPlantBlock extends TallFlowerBlock {
    protected final Flora flora;
    private final TagKey<Block> soil;

    public TallPlantBlock(Flora flora, Properties properties) {
        super(properties);
        this.flora = flora;
        this.soil = PlantBlock.soil(flora);
    }

    @Override
    protected boolean mayPlaceOn(BlockState ground, BlockGetter level, BlockPos pos) {
        return ground.is(soil);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        BlockState ground = level.getBlockState(below);
        if (state.getValue(HALF) == DoubleBlockHalf.UPPER) {
            return ground.is(this) && ground.getValue(HALF) == DoubleBlockHalf.LOWER;
        }
        return mayPlaceOn(ground, level, below);
    }
}
