/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Lotus and water lily: a pad on the water with a bloom of several petals on it.
 * In: its line in Flora. Out: a flat pad to walk on, the rare gilded one glows and sheds pollen.
 * INVARIANT: the pad lies 1/16 above the block below, clear of the water surface, also with waves of NeptuneWater.
 */
package woldan.chloris.block;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.WaterlilyBlock;
import net.minecraft.world.level.block.state.BlockState;
import woldan.chloris.core.Flora;

public final class LotusBlock extends WaterlilyBlock {
    private final Flora flora;

    public LotusBlock(Flora flora, Properties properties) {
        super(properties);
        this.flora = flora;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (flora.pollen >= 0 && random.nextInt(8) == 0) {
            PlantEffects.drift(level, pos, random, flora.pollen, 0.4);
        }
    }
}
