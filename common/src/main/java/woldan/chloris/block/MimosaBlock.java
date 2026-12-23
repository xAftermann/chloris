/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Touch-me-not. Every touch folds its leaves, about seven seconds later they open again.
 * In: anything alive that walks through or a click. Out: FOLDED and a rustle.
 * INVARIANT: it opens only once nobody stands in it any more.
 */
package woldan.chloris.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import woldan.chloris.core.Flora;
import woldan.chloris.core.PlantRules;
import woldan.chloris.platform.PlantBlock;
import woldan.chloris.registry.ChlorisSounds;

public final class MimosaBlock extends PlantBlock {
    public static final BooleanProperty FOLDED = BooleanProperty.create("folded");
    private static final VoxelShape SHAPE = box(2, 0, 2, 14, 10, 14);

    public MimosaBlock(Flora flora, Properties properties) {
        super(flora, properties);
        registerDefaultState(defaultBlockState().setValue(FOLDED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FOLDED);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    private void fold(BlockState state, ServerLevel level, BlockPos pos) {
        level.setBlock(pos, state.setValue(FOLDED, true), 2);
        level.scheduleTick(pos, this, PlantRules.FOLD_TICKS);
        PlantEffects.play(level, pos, ChlorisSounds.MIMOSA_FOLD.get(), 0.7F, 1.2F + level.getRandom().nextFloat() * 0.3F);
        PlantEffects.play(level, pos, ChlorisSounds.LEAF_RUSTLE.get(), 0.4F, 1.6F);
    }

    @Override
    protected void brushed(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!state.getValue(FOLDED) && level instanceof ServerLevel server && entity instanceof LivingEntity
                && !entity.isSpectator()) {
            fold(state, server, pos);
        }
    }

    @Override
    protected boolean touched(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
        if (state.getValue(FOLDED) || !stack.isEmpty()) {
            return false;
        }
        if (level instanceof ServerLevel server) {
            fold(state, server, pos);
        }
        return true;
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(FOLDED)) {
            return;
        }
        if (level.getEntitiesOfClass(LivingEntity.class, new AABB(pos)).isEmpty()) {
            level.setBlock(pos, state.setValue(FOLDED, false), 2);
            PlantEffects.play(level, pos, ChlorisSounds.LEAF_RUSTLE.get(), 0.25F, 1.1F);
        } else {
            level.scheduleTick(pos, this, 20);
        }
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(FOLDED) && !level.getBlockTicks().hasScheduledTick(pos, this)) {
            level.scheduleTick(pos, this, 1);
        }
    }
}
