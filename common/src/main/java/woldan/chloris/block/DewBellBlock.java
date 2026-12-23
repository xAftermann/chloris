/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The dew bell collects dew at sunrise and rain at any time, waters fields and rings when someone passes.
 * In: random ticks, passers-by and glass bottles. Out: WATER 0 to 2, RINGING, wet farmland, fresh dew.
 * INVARIANT: watering a field or filling a bottle costs one level, water never comes from nothing.
 * INVARIANT: RINGING blocks a new chime until its scheduled tick, a crowd does not turn it into noise.
 */
package woldan.chloris.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import woldan.chloris.core.Flora;
import woldan.chloris.core.PlantRules;
import woldan.chloris.platform.ChlorisVersionBridge;
import woldan.chloris.platform.PlantBlock;
import woldan.chloris.registry.ChlorisItems;
import woldan.chloris.registry.ChlorisSounds;

public final class DewBellBlock extends PlantBlock {
    public static final IntegerProperty WATER = IntegerProperty.create("water", 0, PlantRules.BELL_FULL);
    public static final BooleanProperty RINGING = BooleanProperty.create("ringing");
    private static final VoxelShape SHAPE = box(3, 0, 3, 13, 14, 13);

    public DewBellBlock(Flora flora, Properties properties) {
        super(flora, properties);
        registerDefaultState(defaultBlockState().setValue(WATER, 0).setValue(RINGING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WATER, RINGING);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(RINGING) && !level.getBlockTicks().hasScheduledTick(pos, this)) {
            level.scheduleTick(pos, this, 1);
            return;
        }
        int water = state.getValue(WATER);
        if (water > 0 && moisten(level, pos)) {
            water--;
        }
        boolean rain = level.isRainingAt(pos.above());
        if (rain || ChlorisVersionBridge.hasDays(level) && level.canSeeSky(pos)) {
            water = PlantRules.bell(water, rain, level.getDayTime());
        }
        if (water != state.getValue(WATER)) {
            level.setBlock(pos, state.setValue(WATER, water), 2);
        }
    }

    /** Wets the driest fields around the roots, false when there is nothing to do. */
    private static boolean moisten(ServerLevel level, BlockPos pos) {
        boolean wet = false;
        for (BlockPos near : BlockPos.betweenClosed(pos.offset(-2, -1, -2), pos.offset(2, 0, 2))) {
            BlockState field = level.getBlockState(near);
            if (field.is(Blocks.FARMLAND) && field.getValue(FarmBlock.MOISTURE) < 4) {
                level.setBlock(near, field.setValue(FarmBlock.MOISTURE, FarmBlock.MAX_MOISTURE), 2);
                wet = true;
            }
        }
        return wet;
    }

    private void ring(BlockState state, ServerLevel level, BlockPos pos) {
        level.setBlock(pos, state.setValue(RINGING, true), 2);
        level.scheduleTick(pos, this, PlantRules.RING_TICKS);
        // A full bell sounds deeper, the second voice makes it a chord
        float pitch = 1.5F - state.getValue(WATER) * 0.2F;
        PlantEffects.play(level, pos, ChlorisSounds.BELL_CHIME.get(), 0.7F, pitch);
        PlantEffects.play(level, pos, ChlorisSounds.BELL_CHIME.get(), 0.4F, pitch * 1.26F);
        if (state.getValue(WATER) > 0) {
            PlantEffects.burst(level, pos, ParticleTypes.SPLASH, 6, 0.5, 0.2);
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.setBlock(pos, state.setValue(RINGING, false), 2);
    }

    @Override
    protected void brushed(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!state.getValue(RINGING) && level instanceof ServerLevel server && entity instanceof LivingEntity
                && !entity.isSpectator() && !entity.isSteppingCarefully()) {
            ring(state, server, pos);
        }
    }

    @Override
    protected boolean touched(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
        if (stack.is(Items.GLASS_BOTTLE) && state.getValue(WATER) > 0) {
            if (!level.isClientSide()) {
                PlantEffects.take(player, stack);
                PlantEffects.give(player, new ItemStack(ChlorisItems.FRESH_DEW.get()));
                PlantEffects.play(level, pos, SoundEvents.BOTTLE_FILL, 1.0F, 1.3F);
                level.setBlock(pos, state.setValue(WATER, state.getValue(WATER) - 1), 2);
            }
            return true;
        }
        if (!stack.isEmpty() || state.getValue(RINGING)) {
            return false;
        }
        if (level instanceof ServerLevel server) {
            ring(state, server, pos);
        }
        return true;
    }
}
