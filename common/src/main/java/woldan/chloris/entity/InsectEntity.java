/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * How flies, butterflies and moths find their way: look around, pick a goal, flutter there, rest, go on.
 * In: the hooks likes, height, arrived and so on of each order. Out: movement on the server.
 * INVARIANT: one thin layer of blocks is looked at every LOOK ticks, never a whole cube at once.
 * INVARIANT: insects that came by themselves leave again, released ones stay for good.
 */
package woldan.chloris.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import woldan.chloris.core.Insect;
import woldan.chloris.platform.InsectBase;

public abstract class InsectEntity extends InsectBase {
    private static final int LOOK = 10;
    private static final int WIDE = 7;
    private static final int UP = 3;
    private static final int LAYERS = UP * 2 + 1;

    protected final Insect.Order order;
    private Vec3 goal;
    /** The block behind the goal, null when it only flies about. */
    private BlockPos target;
    private int patience;
    private int rest;
    private int layer;
    /** The best thing seen in this round, and in the one before. */
    private BlockPos seen;
    private int seenRank;
    private BlockPos known;
    private BlockPos last;

    protected InsectEntity(EntityType<? extends InsectEntity> type, Level level, Insect.Order order) {
        super(type, level);
        this.order = order;
        if (!level.isClientSide()) {
            variant(random.nextInt(order.count()));
        }
        layer = random.nextInt(LAYERS);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 2.0);
    }

    public Insect insect() {
        return order.get(variant());
    }

    // ---------------------------------------------------------------- hooks

    /** 0 for a block it does not care about, more for a better one. */
    protected abstract int likes(ServerLevel level, BlockState state, BlockPos pos);

    /** Where to fly to at a block it likes. */
    protected abstract Vec3 seat(ServerLevel level, BlockPos pos);

    /** Ticks it sits there, 0 to move on at once. */
    protected abstract int arrived(ServerLevel level, BlockPos pos);

    /** The end of a rest. */
    protected void rested(ServerLevel level, BlockPos pos) {
    }

    protected abstract double speed();

    /** How far it is thrown about in the air. */
    protected abstract double flutter();

    // ---------------------------------------------------------------- mind

    @Override
    protected void think(ServerLevel level) {
        if (!isPersistenceRequired() && random.nextInt(300) == 0
                && !Insect.active(order, level.getDayTime(), level.isRainingAt(blockPosition()))) {
            discard();
            return;
        }
        if (rest > 0) {
            setDeltaMovement(Vec3.ZERO);
            if (--rest == 0 || hurtTime > 0 || target != null && likes(level, level.getBlockState(target), target) == 0) {
                BlockPos pos = target;
                boolean calm = rest == 0;
                rest = 0;
                resting(false);
                target = null;
                goal = null;
                if (calm && pos != null) {
                    rested(level, pos);
                }
            }
            return;
        }
        if ((tickCount + getId()) % LOOK == 0) {
            look(level);
        }
        if (goal == null || --patience <= 0 || horizontalCollision && random.nextInt(8) == 0) {
            choose(level);
        }
        Vec3 way = goal.subtract(position());
        if (way.lengthSqr() < 0.06) {
            if (target != null) {
                last = target;
                rest = arrived(level, target);
                resting(rest > 0);
            }
            if (rest == 0) {
                target = null;
                goal = null;
            }
            return;
        }
        fly(way);
    }

    private void fly(Vec3 way) {
        double distance = way.length();
        // Slower and calmer close to the goal, otherwise it would circle around the flower forever
        double calm = Math.min(1.0, distance / 1.5);
        double shake = flutter() * calm;
        Vec3 push = way.scale(Math.min(speed(), distance * 0.4) / distance).add((random.nextDouble() - 0.5) * shake,
                Math.sin((tickCount + getId()) * 0.7) * shake * 0.5 + (random.nextDouble() - 0.4) * shake * 0.5,
                (random.nextDouble() - 0.5) * shake);
        Vec3 speed = getDeltaMovement().scale(0.6).add(push.scale(0.4));
        setDeltaMovement(speed);
        if (speed.horizontalDistanceSqr() > 1.0E-4) {
            float yaw = (float) (Mth.atan2(speed.z, speed.x) * Mth.RAD_TO_DEG) - 90.0F;
            setYRot(getYRot() + Mth.wrapDegrees(yaw - getYRot()) * 0.3F);
            yBodyRot = getYRot();
            yHeadRot = getYRot();
        }
    }

    /** One layer of the surroundings. */
    private void look(ServerLevel level) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        BlockPos home = blockPosition();
        int y = home.getY() - UP + layer;
        for (int x = -WIDE; x <= WIDE; x++) {
            for (int z = -WIDE; z <= WIDE; z++) {
                pos.set(home.getX() + x, y, home.getZ() + z);
                if (!level.isLoaded(pos)) {
                    continue;
                }
                int rank = likes(level, level.getBlockState(pos), pos);
                // The same rank again wins now and then, so not all of them go to the same flower
                if (rank > 0 && !pos.equals(last) && (rank > seenRank || rank == seenRank && random.nextInt(3) == 0)) {
                    seen = pos.immutable();
                    seenRank = rank;
                }
            }
        }
        if (++layer >= LAYERS) {
            layer = 0;
            known = seen;
            seen = null;
            seenRank = 0;
        }
    }

    private void choose(ServerLevel level) {
        target = null;
        patience = 60 + random.nextInt(60);
        BlockPos liked = known != null ? known : seen;
        known = null;
        if (liked != null && level.isLoaded(liked) && likes(level, level.getBlockState(liked), liked) > 0) {
            target = liked;
            goal = seat(level, liked);
            patience = 200;
            return;
        }
        for (int i = 0; i < 6; i++) {
            BlockPos next = blockPosition().offset(random.nextInt(11) - 5, random.nextInt(5) - 2 - (high(level) ? 2 : 0), random.nextInt(11) - 5);
            if (level.isLoaded(next) && level.getBlockState(next).isAir()) {
                goal = Vec3.atCenterOf(next);
                return;
            }
        }
        goal = position().add(0.0, isInWater() ? 1.0 : 0.3, 0.0);
        patience = 20;
    }

    private boolean high(ServerLevel level) {
        BlockPos.MutableBlockPos pos = blockPosition().mutable();
        for (int i = 0; i < 4; i++) {
            pos.move(0, -1, 0);
            if (!level.getBlockState(pos).isAir()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return true;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return null;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return null;
    }
}
