/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Writes the worm soils of one world to disk, as data/chloris_worms.dat of its dimension.
 * In: the ledger of core. Out: the store of a world, read once and kept by the game.
 * INVARIANT: whoever changes the ledger calls setDirty, otherwise the change is lost with the server.
 * INVARIANT: marks holds entities of loaded chunks only and is never saved.
 */
package woldan.chloris.platform;

import com.mojang.serialization.Codec;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import woldan.chloris.core.WormLedger;
import woldan.chloris.entity.SoilMark;
//? if >=1.21.5
import net.minecraft.world.level.saveddata.SavedDataType;
//? else
//~ import net.minecraft.nbt.CompoundTag;
//? end
//? if >=1.20.5 && <1.21.5
//~ import net.minecraft.core.HolderLookup;
//? end

public final class WormStore extends SavedData {
    private static final String NAME = "chloris_worms";
    //? if >=1.21.5
    private static final Codec<WormStore> CODEC = Codec.LONG_STREAM.xmap(data -> new WormStore(WormLedger.load(data.toArray())),
            store -> java.util.stream.LongStream.of(store.ledger.save())).fieldOf("soils").codec();
    private static final SavedDataType<WormStore> TYPE = new SavedDataType<>(NAME, () -> new WormStore(new WormLedger()), CODEC,
            DataFixTypes.SAVED_DATA_RANDOM_SEQUENCES);
    //? elif >=1.20.5
    //~ private static final Factory<WormStore> TYPE = new Factory<>(() -> new WormStore(new WormLedger()),
    //~         (data, lookup) -> read(data), DataFixTypes.SAVED_DATA_RANDOM_SEQUENCES);
    //? elif >=1.20.2
    //~ private static final Factory<WormStore> TYPE = new Factory<>(() -> new WormStore(new WormLedger()), WormStore::read,
    //~         DataFixTypes.SAVED_DATA_RANDOM_SEQUENCES);
    //? end

    public final WormLedger ledger;
    public final Map<Long, SoilMark> marks = new HashMap<>();

    private WormStore(WormLedger ledger) {
        this.ledger = ledger;
    }

    public static WormStore of(ServerLevel level) {
        //? if >=1.21.5
        return level.getDataStorage().computeIfAbsent(TYPE);
        //? elif >=1.20.2
        //~ return level.getDataStorage().computeIfAbsent(TYPE, NAME);
        //? else
        //~ return level.getDataStorage().computeIfAbsent(WormStore::read, () -> new WormStore(new WormLedger()), NAME);
        //? end
    }

    //? if <1.21.5
    //~ private static WormStore read(CompoundTag data) {
    //~     return new WormStore(WormLedger.load(data.getLongArray("soils")));
    //~ }
    //? end
    //? if >=1.20.5 && <1.21.5
    //~ @Override
    //~ public CompoundTag save(CompoundTag data, HolderLookup.Provider lookup) {
    //~     data.putLongArray("soils", ledger.save());
    //~     return data;
    //~ }
    //? elif <1.20.5
    //~ @Override
    //~ public CompoundTag save(CompoundTag data) {
    //~     data.putLongArray("soils", ledger.save());
    //~     return data;
    //~ }
    //? end
}
