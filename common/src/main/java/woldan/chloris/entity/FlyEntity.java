/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The fly: small, loud and always hungry.
 * In: composters, worm soil and the sweet smell of carnivorous plants. Out: a meal for one of them.
 * INVARIANT: the plants themselves catch it (PlantEffects.insect), the fly only comes too close.
 */
package woldan.chloris.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import woldan.chloris.core.Insect;
import woldan.chloris.registry.ChlorisSounds;
import woldan.chloris.registry.ChlorisTags;
import woldan.chloris.world.WormSoil;

public final class FlyEntity extends InsectEntity {
    public FlyEntity(EntityType<? extends FlyEntity> type, Level level) {
        super(type, level, Insect.Order.FLY);
    }

    @Override
    protected int likes(ServerLevel level, BlockState state, BlockPos pos) {
        if (state.is(ChlorisTags.LURES)) {
            return 3;
        }
        return state.is(ChlorisTags.FLY_BAIT) ? 2 : state.is(ChlorisTags.WORM_SOIL) && WormSoil.fertile(level, pos) ? 1 : 0;
    }

    @Override
    protected Vec3 seat(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.is(ChlorisTags.LURES)) {
            // Right into the trap, or first a curious round above it
            return random.nextInt(3) == 0 ? Vec3.atCenterOf(pos).add(random.nextDouble() - 0.5, 1.0, random.nextDouble() - 0.5)
                    : Vec3.atCenterOf(pos);
        }
        return new Vec3(pos.getX() + 0.2 + random.nextDouble() * 0.6, pos.getY() + 1.02, pos.getZ() + 0.2 + random.nextDouble() * 0.6);
    }

    @Override
    protected int arrived(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos).is(ChlorisTags.LURES) ? 0 : 20 + random.nextInt(60);
    }

    @Override
    protected double speed() {
        return 0.24;
    }

    @Override
    protected double flutter() {
        return 0.30;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return resting() ? null : ChlorisSounds.FLY_BUZZ.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 120;
    }

    @Override
    protected float getSoundVolume() {
        return 0.25F;
    }
}
