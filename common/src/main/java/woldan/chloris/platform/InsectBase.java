/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The part of a small flying animal that is written differently from version to version.
 * In: the hooks think and remember. Out: a mob without goals and path finding, light enough to have many.
 * INVARIANT: think runs on the server only, the client gets position, variant and rest from the game.
 * INVARIANT: the only saved number is the variant, everything else can be found again.
 */
package woldan.chloris.platform;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
//? if >=1.21.6
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//? else
//~ import net.minecraft.nbt.CompoundTag;
//? end

public abstract class InsectBase extends AmbientCreature {
    private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(InsectBase.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> RESTING = SynchedEntityData.defineId(InsectBase.class, EntityDataSerializers.BOOLEAN);

    protected InsectBase(EntityType<? extends InsectBase> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    /** One step of its small mind, every tick on the server. */
    protected abstract void think(ServerLevel level);

    public int variant() {
        return entityData.get(VARIANT);
    }

    public void variant(int variant) {
        entityData.set(VARIANT, variant);
    }

    public boolean resting() {
        return entityData.get(RESTING);
    }

    protected void resting(boolean resting) {
        entityData.set(RESTING, resting);
    }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel server && isAlive()) {
            think(server);
        }
    }

    //? if >=1.20.5
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(VARIANT, 0);
        builder.define(RESTING, false);
    }
    //? else
    //~ @Override
    //~ protected void defineSynchedData() {
    //~     super.defineSynchedData();
    //~     entityData.define(VARIANT, 0);
    //~     entityData.define(RESTING, false);
    //~ }
    //? end

    //? if >=1.21.6
    @Override
    protected void addAdditionalSaveData(ValueOutput data) {
        super.addAdditionalSaveData(data);
        data.putInt("Variant", variant());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput data) {
        super.readAdditionalSaveData(data);
        variant(data.getIntOr("Variant", 0));
    }
    //? else
    //~ @Override
    //~ public void addAdditionalSaveData(CompoundTag data) {
    //~     super.addAdditionalSaveData(data);
    //~     data.putInt("Variant", variant());
    //~ }
    //~
    //~ @Override
    //~ public void readAdditionalSaveData(CompoundTag data) {
    //~     super.readAdditionalSaveData(data);
    //? end
    //? if >=1.21.5 && <1.21.6
    //~     variant(data.getIntOr("Variant", 0));
    //~ }
    //? elif <1.21.5
    //~     variant(data.getInt("Variant"));
    //~ }
    //? end

    // ---------------------------------------------------------------- nothing pushes it, nothing weighs it down

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(Entity other) {
    }

    @Override
    protected void pushEntities() {
    }

    @Override
    protected void checkFallDamage(double way, boolean ground, BlockState state, BlockPos pos) {
    }
}
