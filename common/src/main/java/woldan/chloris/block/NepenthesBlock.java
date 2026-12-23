/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The pitcher plant with its hanging cups. Not the pitcher plant of the game, that one is a flower of the sniffer.
 * In: random ticks, rain, drowned insects and glass bottles. Out: FLUID 0 to 3 and pitcher nectar.
 * INVARIANT: only a full plant gives nectar, and the bottle empties it.
 */
package woldan.chloris.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import woldan.chloris.core.Flora;
import woldan.chloris.core.PlantRules;
import woldan.chloris.platform.PlantBlock;
import woldan.chloris.registry.ChlorisItems;
import woldan.chloris.registry.ChlorisSounds;

public final class NepenthesBlock extends PlantBlock {
    public static final IntegerProperty FLUID = IntegerProperty.create("fluid", 0, PlantRules.FULL);
    private static final VoxelShape SHAPE = box(2, 0, 2, 14, 15, 14);

    public NepenthesBlock(Flora flora, Properties properties) {
        super(flora, properties);
        registerDefaultState(defaultBlockState().setValue(FLUID, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FLUID);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    private void fill(BlockState state, ServerLevel level, BlockPos pos, int fluid) {
        if (fluid != state.getValue(FLUID)) {
            level.setBlock(pos, state.setValue(FLUID, fluid), 2);
            PlantEffects.play(level, pos, ChlorisSounds.PITCHER_DRIP.get(), 0.5F, 0.8F + fluid * 0.15F);
        }
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return state.getValue(FLUID) < PlantRules.FULL;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        fill(state, level, pos, PlantRules.pitcher(state.getValue(FLUID), level.isRainingAt(pos.above()), random.nextDouble()));
    }

    @Override
    protected void brushed(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level instanceof ServerLevel server && PlantEffects.insect(entity)) {
            PlantEffects.burst(server, pos, ParticleTypes.SPLASH, 6, 0.6, 0.1);
            entity.discard();
            fill(state, server, pos, PlantRules.pitcher(state.getValue(FLUID), true, 0.0));
        }
    }

    @Override
    protected boolean touched(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
        if (state.getValue(FLUID) < PlantRules.FULL || !stack.is(Items.GLASS_BOTTLE)) {
            return false;
        }
        if (!level.isClientSide()) {
            PlantEffects.take(player, stack);
            PlantEffects.give(player, new ItemStack(ChlorisItems.PITCHER_NECTAR.get()));
            PlantEffects.play(level, pos, SoundEvents.BOTTLE_FILL, 1.0F, 0.9F);
            level.setBlock(pos, state.setValue(FLUID, 0), 2);
        }
        return true;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(state.getValue(FLUID) == 0 ? 24 : 10) == 0) {
            PlantEffects.drift(level, pos, random, 0xE8B84C, 0.7);
        }
    }
}
