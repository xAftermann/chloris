/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Blossoms that hang from leaves and ceilings: the wisterias and the amber lantern.
 * In: the blocks above and below. Out: TIP for the lowest piece, which has the end of the bloom.
 * INVARIANT: a piece hangs from leaves, from a full face or from its own kind, and falls with what it hangs from.
 */
package woldan.chloris.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import woldan.chloris.core.Flora;
import woldan.chloris.platform.ChlorisVersionBridge;
import woldan.chloris.platform.PlantBlock;

public final class CurtainBlock extends PlantBlock {
    public static final BooleanProperty TIP = BooleanProperty.create("tip");
    private static final VoxelShape SHAPE = box(2, 0, 2, 14, 16, 14);
    private static final VoxelShape END = box(3, 3, 3, 13, 16, 13);

    public CurtainBlock(Flora flora, Properties properties) {
        super(flora, properties);
        registerDefaultState(defaultBlockState().setValue(TIP, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TIP);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(TIP) ? END : SHAPE;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos above = pos.above();
        BlockState holder = level.getBlockState(above);
        return holder.is(this) || holder.is(BlockTags.LEAVES) || holder.isFaceSturdy(level, above, Direction.DOWN);
    }

    @Override
    protected BlockState reshaped(BlockState state, LevelReader level, BlockPos pos) {
        return state.setValue(TIP, !level.getBlockState(pos.below()).is(this));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return reshaped(defaultBlockState(), context.getLevel(), context.getClickedPos());
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (flora.pollen >= 0 && random.nextInt(8) == 0) {
            PlantEffects.drift(level, pos, random, flora.pollen, 0.1);
        } else if (flora.pollen < 0 && state.getValue(TIP) && random.nextInt(40) == 0) {
            int petal = flora == Flora.PURPLE_WISTERIA ? 0xB48AE0 : flora == Flora.PINK_WISTERIA ? 0xF2A6C8 : 0xF4F0FA;
            level.addParticle(ChlorisVersionBridge.dust(petal, 0.6F), pos.getX() + random.nextDouble(), pos.getY() + 0.1,
                    pos.getZ() + random.nextDouble(), 0.0, -0.04, 0.0);
        }
    }
}
