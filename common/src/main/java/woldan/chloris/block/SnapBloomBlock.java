/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The giant snap bloom. It wants three meals, then it bursts into bloom and holds a rare gift.
 * In: food from the hand (tag chloris:snap_bloom_food), insects and scheduled ticks.
 * Out: STAGE 0 to 2 for the meals, 3 satisfied, 4 in bloom, and one item of the tag chloris:snap_bloom_gifts.
 * INVARIANT: the gift comes from the tag, later stages and data packs only add to the tag.
 * INVARIANT: stage 3 always has a scheduled tick or gets one with the next random tick.
 */
package woldan.chloris.block;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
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
import woldan.chloris.platform.ChlorisVersionBridge;
import woldan.chloris.platform.GardenTab;
import woldan.chloris.platform.PlantBlock;
import woldan.chloris.registry.ChlorisSounds;
import woldan.chloris.registry.ChlorisTags;

public final class SnapBloomBlock extends PlantBlock {
    public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, PlantRules.FULL + 1);
    private static final int BLOOM = PlantRules.FULL + 1;
    private static final VoxelShape SHAPE = box(1, 0, 1, 15, 16, 15);

    public SnapBloomBlock(Flora flora, Properties properties) {
        super(flora, properties);
        registerDefaultState(defaultBlockState().setValue(STAGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STAGE);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    private void feed(BlockState state, ServerLevel level, BlockPos pos) {
        int stage = state.getValue(STAGE) + 1;
        level.setBlock(pos, state.setValue(STAGE, stage), 2);
        PlantEffects.play(level, pos, ChlorisSounds.FLYTRAP_SNAP.get(), 1.0F, 0.6F);
        PlantEffects.play(level, pos, ChlorisSounds.SNAP_BLOOM_FEAST.get(), 0.8F, 0.7F);
        PlantEffects.burst(level, pos, ParticleTypes.ITEM_SLIME, 8, 1.0, 0.3);
        if (stage == PlantRules.FULL) {
            level.scheduleTick(pos, this, PlantRules.SATED_TICKS);
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(STAGE) == PlantRules.FULL) {
            level.setBlock(pos, state.setValue(STAGE, BLOOM), 2);
            PlantEffects.play(level, pos, ChlorisSounds.SNAP_BLOOM_BLOOM.get(), 1.0F, 0.9F);
            PlantEffects.burst(level, pos, ChlorisVersionBridge.dust(0xFF6FA8, 1.4F), 40, 1.2, 0.5);
            PlantEffects.burst(level, pos, ChlorisVersionBridge.dust(0xFFD65C, 1.0F), 25, 1.3, 0.4);
        }
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(STAGE) == PlantRules.FULL && !level.getBlockTicks().hasScheduledTick(pos, this)) {
            level.scheduleTick(pos, this, PlantRules.SATED_TICKS);
        }
    }

    @Override
    protected void brushed(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level instanceof ServerLevel server && state.getValue(STAGE) < PlantRules.FULL && PlantEffects.insect(entity)) {
            entity.discard();
            feed(state, server, pos);
        }
    }

    @Override
    protected boolean touched(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
        int stage = state.getValue(STAGE);
        boolean food = stage < PlantRules.FULL && stack.is(ChlorisTags.SNAP_BLOOM_FOOD);
        if (!food && stage != BLOOM) {
            return false;
        }
        if (level instanceof ServerLevel server) {
            if (food) {
                PlantEffects.take(player, stack);
                feed(state, server, pos);
            } else {
                List<ItemStack> gifts = new ArrayList<>();
                for (Holder<Item> gift : BuiltInRegistries.ITEM.getTagOrEmpty(ChlorisTags.SNAP_BLOOM_GIFTS)) {
                    gifts.add(new ItemStack(gift.value()));
                }
                if (!gifts.isEmpty()) {
                    PlantEffects.give(player, gifts.get(server.getRandom().nextInt(gifts.size())));
                }
                GardenTab.done(player, "snapbloom");
                PlantEffects.play(level, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, 1.0F, 0.7F);
                level.setBlock(pos, state.setValue(STAGE, 0), 2);
            }
        }
        return true;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(state.getValue(STAGE) == BLOOM ? 4 : 25) == 0) {
            PlantEffects.drift(level, pos, random, state.getValue(STAGE) == BLOOM ? 0xFFB3D1 : 0xD98AA8, 1.0);
        }
    }
}
