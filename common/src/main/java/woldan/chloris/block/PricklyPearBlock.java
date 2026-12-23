/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The prickly pear: a bloom, then a green and at last a ripe fruit, all of it with thorns.
 * In: random ticks, bone meal, hands and careless walkers. Out: FRUIT 0 to 2, fruits and small scratches.
 * INVARIANT: shears protect the hand, sneaking protects the walker, and a scratch is half a heart at most.
 */
package woldan.chloris.block;

import net.minecraft.core.BlockPos;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import woldan.chloris.core.Flora;
import woldan.chloris.platform.PlantBlock;
import woldan.chloris.registry.ChlorisItems;

public final class PricklyPearBlock extends PlantBlock {
    public static final IntegerProperty FRUIT = BlockStateProperties.AGE_2;
    private static final VoxelShape SHAPE = box(2, 0, 2, 14, 13, 14);

    public PricklyPearBlock(Flora flora, Properties properties) {
        super(flora, properties);
        registerDefaultState(defaultBlockState().setValue(FRUIT, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FRUIT);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return state.getValue(FRUIT) < 2;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(FRUIT) < 2 && random.nextInt(6) == 0) {
            grow(state, level, pos, random);
        }
    }

    @Override
    protected boolean canGrow(BlockState state) {
        return state.getValue(FRUIT) < 2;
    }

    @Override
    protected void grow(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.setBlock(pos, state.setValue(FRUIT, Math.min(2, state.getValue(FRUIT) + 1)), 2);
    }

    @Override
    protected boolean touched(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
        if (state.getValue(FRUIT) < 2) {
            return false;
        }
        if (level instanceof ServerLevel server) {
            PlantEffects.give(player, new ItemStack(ChlorisItems.PRICKLY_PEAR_FRUIT.get(), 1 + server.getRandom().nextInt(2)));
            PlantEffects.play(level, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, 0.8F, 0.9F);
            level.setBlock(pos, state.setValue(FRUIT, 0), 2);
            if (!stack.is(Items.SHEARS)) {
                player.hurt(level.damageSources().cactus(), 1.0F);
            }
        }
        return true;
    }

    @Override
    protected void brushed(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level instanceof ServerLevel && entity instanceof LivingEntity && !entity.isSteppingCarefully()
                && !PlantEffects.insect(entity) && entity.tickCount % 20 == 0) {
            entity.hurt(level.damageSources().cactus(), 1.0F);
        }
    }
}
