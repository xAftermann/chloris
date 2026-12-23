/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The sundew, whose glistening drops hold on to whatever is small.
 * In: small creatures, random ticks, bone meal and hands. Out: slow creatures, RESIN 0 to 3 and sticky dew resin.
 * INVARIANT: players and everything wider than 0.7 blocks walk through freely.
 */
package woldan.chloris.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import woldan.chloris.core.Flora;
import woldan.chloris.core.PlantRules;
import woldan.chloris.platform.PlantBlock;
import woldan.chloris.registry.ChlorisItems;
import woldan.chloris.registry.ChlorisSounds;

public final class SundewBlock extends PlantBlock {
    public static final IntegerProperty RESIN = IntegerProperty.create("resin", 0, PlantRules.FULL);
    private static final VoxelShape SHAPE = box(2, 0, 2, 14, 9, 14);
    private static final Vec3 GLUE = new Vec3(0.35, 0.4, 0.35);

    public SundewBlock(Flora flora, Properties properties) {
        super(flora, properties);
        registerDefaultState(defaultBlockState().setValue(RESIN, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(RESIN);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return state.getValue(RESIN) < PlantRules.FULL;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int resin = PlantRules.sundew(state.getValue(RESIN), random.nextDouble());
        if (resin != state.getValue(RESIN)) {
            level.setBlock(pos, state.setValue(RESIN, resin), 2);
        }
    }

    @Override
    protected boolean canGrow(BlockState state) {
        return state.getValue(RESIN) < PlantRules.FULL;
    }

    @Override
    protected void grow(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.setBlock(pos, state.setValue(RESIN, PlantRules.sundew(state.getValue(RESIN), 0.0)), 2);
    }

    @Override
    protected void brushed(BlockState state, Level level, BlockPos pos, Entity entity) {
        boolean insect = PlantEffects.insect(entity);
        if (!insect && (!(entity instanceof LivingEntity) || entity instanceof Player || entity.getBbWidth() > 0.7F)) {
            return;
        }
        entity.makeStuckInBlock(state, GLUE);
        if (insect && level instanceof ServerLevel server && server.getRandom().nextInt(60) == 0) {
            entity.discard();
            PlantEffects.play(level, pos, ChlorisSounds.SUNDEW_SQUELCH.get(), 0.6F, 1.2F);
            PlantEffects.burst(server, pos, ParticleTypes.ITEM_SLIME, 5, 0.4, 0.15);
            grow(state, server, pos, server.getRandom());
        }
    }

    @Override
    protected boolean touched(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
        if (state.getValue(RESIN) < PlantRules.FULL || stack.is(Items.BONE_MEAL)) {
            return false;
        }
        if (!level.isClientSide()) {
            PlantEffects.give(player, new ItemStack(ChlorisItems.STICKY_DEW_RESIN.get(), 1 + level.getRandom().nextInt(2)));
            PlantEffects.play(level, pos, ChlorisSounds.SUNDEW_SQUELCH.get(), 0.9F, 1.0F);
            level.setBlock(pos, state.setValue(RESIN, 0), 2);
        }
        return true;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(RESIN) > 0 && random.nextInt(14 - 3 * state.getValue(RESIN)) == 0) {
            PlantEffects.drift(level, pos, random, 0xFF9DB0, 0.35);
        }
    }
}
