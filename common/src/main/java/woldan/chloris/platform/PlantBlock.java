/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The base of all plants that take one block, with the calls that every version of the game writes differently.
 * In: the calls of the game. Out: the plain hooks brushed, touched, reshaped, canGrow and grow for the plants.
 * INVARIANT: plants override the hooks and never entityInside, use, useItemOn or updateShape themselves.
 * INVARIANT: a plant has no block entity. All it knows is in its block state, all timing in ticks the game saves.
 * INVARIANT: canSurvive asks for the own soil tag alone, Forge would only allow the plant types it knows.
 */
package woldan.chloris.platform;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if >=1.20.5 && <1.21.2
//~ import net.minecraft.world.ItemInteractionResult;
//? end
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
//? if >=1.21.5
import net.minecraft.world.entity.InsideBlockEffectApplier;
//? end
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
//? if >=1.21.2
import net.minecraft.world.level.ScheduledTickAccess;
//? end
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import woldan.chloris.core.Flora;

public abstract class PlantBlock extends FlowerBlock implements BonemealableBlock {
    protected final Flora flora;
    private final TagKey<Block> soil;

    protected PlantBlock(Flora flora, Properties properties) {
        super(flora.light > 0 ? MobEffects.NIGHT_VISION : MobEffects.REGENERATION, 6, properties);
        this.flora = flora;
        this.soil = soil(flora);
    }

    /** The block tag a plant grows on. */
    public static TagKey<Block> soil(Flora flora) {
        return ChlorisVersionBridge.tag(Registries.BLOCK, "grows_on/" + flora.soil.name().toLowerCase(java.util.Locale.ROOT));
    }

    // ---------------------------------------------------------------- hooks

    /** Something is inside of the plant, called every tick on both sides. */
    protected void brushed(BlockState state, Level level, BlockPos pos, Entity entity) {
    }

    /** A click with whatever is in the hand, also nothing. True when the plant did something with it. */
    protected boolean touched(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
        return false;
    }

    /** Fits the look to the neighbors. Only called when the plant stays. */
    protected BlockState reshaped(BlockState state, LevelReader level, BlockPos pos) {
        return state;
    }

    /** Whether bone meal helps. */
    protected boolean canGrow(BlockState state) {
        return false;
    }

    protected void grow(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
    }

    // ---------------------------------------------------------------- the game

    @Override
    protected boolean mayPlaceOn(BlockState ground, BlockGetter level, BlockPos pos) {
        return ground.is(soil);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        return mayPlaceOn(level.getBlockState(below), level, below);
    }

    //? if >=1.21.2
    @Override
    public BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
            Direction side, BlockPos otherPos, BlockState other, RandomSource random) {
        BlockState next = super.updateShape(state, level, ticks, pos, side, otherPos, other, random);
    //? else
    //~ @Override
    //~ public BlockState updateShape(BlockState state, Direction side, BlockState other, LevelAccessor level, BlockPos pos,
    //~         BlockPos otherPos) {
    //~     BlockState next = super.updateShape(state, side, other, level, pos, otherPos);
    //? end
        return next.is(this) ? reshaped(next, level, pos) : next;
    }

    //? if >=1.21.9
    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean precise) {
    //? elif >=1.21.5
    //~ @Override
    //~ public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects) {
    //? else
    //~ @Override
    //~ public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
    //? end
        brushed(state, level, pos, entity);
    }

    //? if >=1.21.2
    @Override
    public InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        return touched(state, level, pos, player, hand, stack) ? InteractionResult.SUCCESS
                : super.useItemOn(stack, state, level, pos, player, hand, hit);
    }
    //? elif >=1.20.5
    //~ @Override
    //~ public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
    //~         InteractionHand hand, BlockHitResult hit) {
    //~     return touched(state, level, pos, player, hand, stack) ? ItemInteractionResult.sidedSuccess(level.isClientSide())
    //~             : super.useItemOn(stack, state, level, pos, player, hand, hit);
    //~ }
    //? else
    //~ @Override
    //~ public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
    //~         BlockHitResult hit) {
    //~     return touched(state, level, pos, player, hand, player.getItemInHand(hand))
    //~             ? InteractionResult.sidedSuccess(level.isClientSide()) : super.use(state, level, pos, player, hand, hit);
    //~ }
    //? end

    //? if >=1.20.2
    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return canGrow(state);
    }
    //? else
    //~ @Override
    //~ public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, boolean client) {
    //~     return canGrow(state);
    //~ }
    //? end

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        grow(state, level, pos, random);
    }
}
