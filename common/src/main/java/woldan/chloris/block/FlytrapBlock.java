/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The Venus flytrap. Its life is core.TrapPhase, this class connects it to the world.
 * In: insects, players, prey fed by hand and scheduled ticks. Out: PHASE, DEW, sounds, nutrient dew, growing neighbors.
 * INVARIANT: jaws in motion always have a scheduled tick. If one got lost, the next random tick sets a new one.
 * INVARIANT: only insects are eaten. Players feel a small nudge, never damage, and sneaking avoids even that.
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
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import woldan.chloris.core.ChlorisConfig;
import woldan.chloris.core.Flora;
import woldan.chloris.core.TrapPhase;
import woldan.chloris.platform.PlantBlock;
import woldan.chloris.registry.ChlorisItems;
import woldan.chloris.registry.ChlorisSounds;
import woldan.chloris.registry.ChlorisTags;

public final class FlytrapBlock extends PlantBlock {
    public static final IntegerProperty PHASE = IntegerProperty.create("phase", 0, TrapPhase.LAST);
    public static final BooleanProperty DEW = BooleanProperty.create("dew");
    private static final VoxelShape SHAPE = box(2, 0, 2, 14, 11, 14);

    public FlytrapBlock(Flora flora, Properties properties) {
        super(flora, properties);
        registerDefaultState(defaultBlockState().setValue(PHASE, 0).setValue(DEW, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PHASE, DEW);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    private static TrapPhase phase(BlockState state) {
        return TrapPhase.of(state.getValue(PHASE));
    }

    private void enter(ServerLevel level, BlockPos pos, BlockState state, TrapPhase phase) {
        level.setBlock(pos, state.setValue(PHASE, phase.ordinal()), 2);
        schedule(level, pos, phase);
        if (phase == TrapPhase.SNAP_HALF || phase == TrapPhase.MISS_HALF) {
            PlantEffects.play(level, pos, ChlorisSounds.FLYTRAP_SNAP.get(), 0.9F, 1.1F + level.getRandom().nextFloat() * 0.2F);
            PlantEffects.play(level, pos, ChlorisSounds.LEAF_RUSTLE.get(), 0.5F, 1.4F);
        } else if (phase == TrapPhase.OPENING) {
            PlantEffects.play(level, pos, ChlorisSounds.FLYTRAP_OPEN.get(), 0.5F, 1.0F);
        } else if (phase.digesting()) {
            PlantEffects.play(level, pos, ChlorisSounds.SUNDEW_SQUELCH.get(), 0.15F, 0.6F);
        }
    }

    private void schedule(ServerLevel level, BlockPos pos, TrapPhase phase) {
        int length = phase.ticks(ChlorisConfig.digestTicks(level.getRandom().nextDouble()), ChlorisConfig.Carnivorous.REST.asInt() * 20);
        if (length > 0) {
            level.scheduleTick(pos, this, length);
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        TrapPhase phase = phase(state);
        if (phase == TrapPhase.OPEN) {
            return;
        }
        if (phase.digesting()) {
            // The plants in the ring around the trap live from what it leaves
            PlantEffects.nudge(level, pos.offset(random.nextInt(3) - 1, 0, random.nextInt(3) - 1), random);
        }
        enter(level, pos, phase.leavesDew() ? state.setValue(DEW, true) : state, phase.next());
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (phase(state) != TrapPhase.OPEN && !level.getBlockTicks().hasScheduledTick(pos, this)) {
            schedule(level, pos, phase(state));
        }
    }

    @Override
    protected void brushed(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!(level instanceof ServerLevel server) || phase(state) != TrapPhase.OPEN) {
            return;
        }
        if (PlantEffects.insect(entity)) {
            PlantEffects.burst(server, pos, ParticleTypes.CRIT, 5, 0.5, 0.15);
            entity.discard();
            enter(server, pos, state, TrapPhase.OPEN.touched(true));
        } else if (entity instanceof Player player && ChlorisConfig.Carnivorous.NIBBLE.get() && !player.isSpectator()
                && !player.isShiftKeyDown()) {
            nibble(server, state, pos, player);
        }
    }

    private void nibble(ServerLevel level, BlockState state, BlockPos pos, Player player) {
        enter(level, pos, state, TrapPhase.OPEN.touched(false));
        double push = ChlorisConfig.Carnivorous.KNOCKBACK.get();
        Vec3 away = player.position().subtract(Vec3.atBottomCenterOf(pos)).multiply(1.0, 0.0, 1.0);
        away = away.lengthSqr() < 1.0E-4 ? Vec3.directionFromRotation(0.0F, player.getYRot()).scale(-1.0) : away.normalize();
        if (push > 0.0) {
            player.push(away.x * push, push * 0.5, away.z * push);
            player.hurtMarked = true;
        }
    }

    @Override
    protected boolean touched(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
        boolean bottle = stack.is(Items.GLASS_BOTTLE);
        if (state.getValue(DEW) && (stack.isEmpty() || bottle)) {
            if (!level.isClientSide()) {
                if (bottle) {
                    PlantEffects.take(player, stack);
                }
                // A bottle catches every drop
                PlantEffects.give(player, new ItemStack(ChlorisItems.NUTRIENT_DEW.get(), bottle ? 2 : 1));
                PlantEffects.play(level, pos, SoundEvents.BOTTLE_FILL, 0.7F, 1.2F);
                level.setBlock(pos, state.setValue(DEW, false), 2);
            }
            return true;
        }
        if (phase(state) != TrapPhase.OPEN || !(stack.isEmpty() || stack.is(ChlorisTags.TRAP_FOOD))) {
            return false;
        }
        if (level instanceof ServerLevel server) {
            if (stack.isEmpty()) {
                nibble(server, state, pos, player);
            } else {
                PlantEffects.take(player, stack);
                enter(server, pos, state, TrapPhase.OPEN.touched(true));
            }
        }
        return true;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (phase(state) == TrapPhase.OPEN && random.nextInt(20) == 0) {
            PlantEffects.drift(level, pos, random, 0xF2D37A, 0.5);
        } else if (phase(state).digesting() && random.nextInt(12) == 0) {
            level.addParticle(ParticleTypes.ITEM_SLIME, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 0.0, 0.0, 0.0);
        }
    }
}
