/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * An entity without a mind or health: the worm on the ground and the mark of worm soil.
 * In: the hook defaults for its values. Out: an entity that ignores damage and fire.
 * INVARIANT: never saved. A worm on the ground is gone after a restart, the soils themselves are in WormStore.
 */
package woldan.chloris.platform;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
//? if >=1.21.6
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//? else
//~ import net.minecraft.nbt.CompoundTag;
//? end

public abstract class QuietEntity extends Entity {
    protected QuietEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    /** Takes the first value of everything the client has to know. */
    protected interface Defaults {
        <T> void set(EntityDataAccessor<T> key, T value);
    }

    protected abstract void defaults(Defaults defaults);

    //? if >=1.20.5
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        defaults(builder::define);
    }
    //? else
    //~ @Override
    //~ protected void defineSynchedData() {
    //~     defaults(entityData::define);
    //~ }
    //? end

    //? if >=1.21.6
    @Override
    protected void addAdditionalSaveData(ValueOutput data) {
    }

    @Override
    protected void readAdditionalSaveData(ValueInput data) {
    }
    //? else
    //~ @Override
    //~ protected void addAdditionalSaveData(CompoundTag data) {
    //~ }
    //~
    //~ @Override
    //~ protected void readAdditionalSaveData(CompoundTag data) {
    //~ }
    //? end

    //? if >=1.21.2
    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }
    //? else
    //~ @Override
    //~ public boolean hurt(DamageSource source, float amount) {
    //~     return false;
    //~ }
    //? end
}
