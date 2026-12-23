/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The moonbloom, a silver bud by day and a glowing flower at night.
 * In: random ticks and the time of day. Out: OPEN, light and drifting moon pollen.
 * Every flower opens at its own moment within a minute or two of dusk, that is how random ticks fall.
 * INVARIANT: in places without day and night it stays shut.
 */
package woldan.chloris.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import woldan.chloris.core.Flora;
import woldan.chloris.core.PlantRules;
import woldan.chloris.platform.ChlorisVersionBridge;
import woldan.chloris.platform.PlantBlock;

public final class MoonbloomBlock extends PlantBlock {
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    private static final VoxelShape SHAPE = box(4, 0, 4, 12, 13, 12);

    public MoonbloomBlock(Flora flora, Properties properties) {
        super(flora, properties);
        registerDefaultState(defaultBlockState().setValue(OPEN, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(OPEN);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    private static boolean wantsOpen(Level level) {
        return ChlorisVersionBridge.hasDays(level) && PlantRules.night(level.getDayTime());
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(OPEN, wantsOpen(context.getLevel()));
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        boolean open = wantsOpen(level);
        if (open != state.getValue(OPEN)) {
            level.setBlock(pos, state.setValue(OPEN, open), 2);
            PlantEffects.play(level, pos, SoundEvents.BIG_DRIPLEAF_TILT_UP, 0.35F, open ? 1.7F : 1.3F);
            if (open) {
                PlantEffects.burst(level, pos, ChlorisVersionBridge.dust(flora.pollen, 0.8F), 10, 0.7, 0.2);
            }
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(OPEN) && random.nextInt(4) == 0) {
            PlantEffects.drift(level, pos, random, flora.pollen, 0.6);
        }
    }
}
