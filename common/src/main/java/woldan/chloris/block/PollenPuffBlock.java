/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The pollen puff, a ball of pollen that bursts at a touch and helps the plants around it.
 * In: anything alive that moves through it or a click. Out: LOADED, a golden and pink cloud, six extra growth ticks around.
 * INVARIANT: an empty puff does nothing until a random tick loaded it again, so it cannot be used as an endless farm.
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
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import woldan.chloris.core.Flora;
import woldan.chloris.platform.ChlorisVersionBridge;
import woldan.chloris.platform.PlantBlock;
import woldan.chloris.registry.ChlorisSounds;

public final class PollenPuffBlock extends PlantBlock {
    public static final BooleanProperty LOADED = BooleanProperty.create("loaded");
    private static final VoxelShape SHAPE = box(4, 0, 4, 12, 13, 12);

    public PollenPuffBlock(Flora flora, Properties properties) {
        super(flora, properties);
        registerDefaultState(defaultBlockState().setValue(LOADED, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LOADED);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    private void burst(BlockState state, ServerLevel level, BlockPos pos) {
        RandomSource random = level.getRandom();
        level.setBlock(pos, state.setValue(LOADED, false), 2);
        PlantEffects.play(level, pos, ChlorisSounds.PUFF_BURST.get(), 0.8F, 1.0F + random.nextFloat() * 0.3F);
        PlantEffects.burst(level, pos, ChlorisVersionBridge.dust(0xFFD257, 1.3F), 26, 0.8, 0.7);
        PlantEffects.burst(level, pos, ChlorisVersionBridge.dust(0xFF9CC4, 1.1F), 18, 0.9, 0.7);
        for (int i = 0; i < 6; i++) {
            PlantEffects.nudge(level, pos.offset(random.nextInt(7) - 3, random.nextInt(3) - 1, random.nextInt(7) - 3), random);
        }
    }

    @Override
    protected void brushed(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (state.getValue(LOADED) && level instanceof ServerLevel server && entity instanceof LivingEntity
                && !entity.isSpectator() && !entity.isSteppingCarefully()) {
            burst(state, server, pos);
        }
    }

    @Override
    protected boolean touched(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
        if (!state.getValue(LOADED) || !stack.isEmpty()) {
            return false;
        }
        if (level instanceof ServerLevel server) {
            burst(state, server, pos);
        }
        return true;
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return !state.getValue(LOADED);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LOADED) && random.nextInt(2) == 0) {
            level.setBlock(pos, state.setValue(LOADED, true), 2);
        }
    }
}
