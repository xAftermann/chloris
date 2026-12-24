/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * An entity without a mind or health: the worm on the ground and the mark of worm soil.
 * In: the hook defaults for its values. Out: an entity that ignores damage and fire.
 * INVARIANT: only the stacks from keep are saved. A worm on the ground is gone after a restart, the soils are in WormStore.
 */
package woldan.chloris.platform;

import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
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

    /** Hands over the stacks that have to be there after a restart, each with a name. */
    protected void keep(BiConsumer<String, ItemStack> shelf) {
    }

    /** Asks for the same names again, a missing one is an empty stack. */
    protected void recall(Function<String, ItemStack> shelf) {
    }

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
        keep((name, stack) -> data.storeNullable(name, ItemStack.CODEC, stack.isEmpty() ? null : stack));
    }

    @Override
    protected void readAdditionalSaveData(ValueInput data) {
        recall(name -> data.read(name, ItemStack.CODEC).orElse(ItemStack.EMPTY));
    }
    //? elif >=1.20.5
    //~ @Override
    //~ protected void addAdditionalSaveData(CompoundTag data) {
    //~     keep((name, stack) -> {
    //~         if (!stack.isEmpty()) {
    //~             data.put(name, stack.save(registryAccess()));
    //~         }
    //~     });
    //~ }
    //~
    //~ @Override
    //~ protected void readAdditionalSaveData(CompoundTag data) {
    //~     recall(name -> data.contains(name) ? ItemStack.parse(registryAccess(), data.get(name)).orElse(ItemStack.EMPTY) : ItemStack.EMPTY);
    //~ }
    //? else
    //~ @Override
    //~ protected void addAdditionalSaveData(CompoundTag data) {
    //~     keep((name, stack) -> data.put(name, stack.save(new CompoundTag())));
    //~ }
    //~
    //~ @Override
    //~ protected void readAdditionalSaveData(CompoundTag data) {
    //~     recall(name -> ItemStack.of(data.getCompound(name)));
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
