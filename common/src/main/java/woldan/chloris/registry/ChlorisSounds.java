/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The sounds of the plants. sounds.json builds each of them out of sounds the game already has.
 * In: nothing. Out: entries in ChlorisRegistry.
 * INVARIANT: plants play these and not the game sounds behind them, so NeptuneAudio can tell them apart by name.
 */
package woldan.chloris.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import woldan.chloris.platform.ChlorisVersionBridge;

public final class ChlorisSounds {
    public static final ChlorisRegistry.Entry<SoundEvent> FLYTRAP_SNAP = sound("plant.flytrap.snap");
    public static final ChlorisRegistry.Entry<SoundEvent> FLYTRAP_OPEN = sound("plant.flytrap.open");
    public static final ChlorisRegistry.Entry<SoundEvent> LEAF_RUSTLE = sound("plant.rustle");
    public static final ChlorisRegistry.Entry<SoundEvent> PITCHER_DRIP = sound("plant.pitcher.drip");
    public static final ChlorisRegistry.Entry<SoundEvent> SUNDEW_SQUELCH = sound("plant.sundew.squelch");
    public static final ChlorisRegistry.Entry<SoundEvent> SNAP_BLOOM_FEAST = sound("plant.snap_bloom.feast");
    public static final ChlorisRegistry.Entry<SoundEvent> SNAP_BLOOM_BLOOM = sound("plant.snap_bloom.bloom");
    public static final ChlorisRegistry.Entry<SoundEvent> MIMOSA_FOLD = sound("plant.mimosa.fold");
    public static final ChlorisRegistry.Entry<SoundEvent> PUFF_BURST = sound("plant.puff.burst");
    public static final ChlorisRegistry.Entry<SoundEvent> BELL_CHIME = sound("plant.bell.chime");

    public static final ChlorisRegistry.Entry<SoundEvent> HYBRID_BLOOM = sound("plant.hybrid.bloom");
    public static final ChlorisRegistry.Entry<SoundEvent> FLY_BUZZ = sound("insect.fly.buzz");
    public static final ChlorisRegistry.Entry<SoundEvent> NET_SWING = sound("item.net.swing");
    public static final ChlorisRegistry.Entry<SoundEvent> NET_CATCH = sound("item.net.catch");
    public static final ChlorisRegistry.Entry<SoundEvent> JAR_CLOSE = sound("item.jar.close");
    public static final ChlorisRegistry.Entry<SoundEvent> JAR_OPEN = sound("item.jar.open");
    public static final ChlorisRegistry.Entry<SoundEvent> WORM_BURROW = sound("worm.burrow");
    public static final ChlorisRegistry.Entry<SoundEvent> WORM_PICK = sound("worm.pick");
    public static final ChlorisRegistry.Entry<SoundEvent> WORM_THROW = sound("worm.throw");

    public static final ChlorisRegistry.Entry<SoundEvent> BITE_CRUNCHY = sound("food.crunchy_solid");
    public static final ChlorisRegistry.Entry<SoundEvent> BITE_SOFT = sound("food.soft_pastry");
    public static final ChlorisRegistry.Entry<SoundEvent> BITE_JUICY = sound("food.juicy_fruit");
    public static final ChlorisRegistry.Entry<SoundEvent> SIP = sound("food.hot_drink_tea");
    public static final ChlorisRegistry.Entry<SoundEvent> SPOON = sound("food.soup_bowl");
    public static final ChlorisRegistry.Entry<SoundEvent> CLINK = sound("food.clink");
    public static final ChlorisRegistry.Entry<SoundEvent> SWALLOW = sound("food.swallow");

    public static final ChlorisRegistry.Entry<SoundEvent> KITCHEN_PLATE = sound("kitchen.plate");
    public static final ChlorisRegistry.Entry<SoundEvent> KITCHEN_POUR = sound("kitchen.pour");
    public static final ChlorisRegistry.Entry<SoundEvent> KITCHEN_BOIL = sound("kitchen.boil");
    public static final ChlorisRegistry.Entry<SoundEvent> KITCHEN_FOAM = sound("kitchen.foam");
    public static final ChlorisRegistry.Entry<SoundEvent> KITCHEN_FIRE = sound("kitchen.fire");
    public static final ChlorisRegistry.Entry<SoundEvent> KITCHEN_BAKED = sound("kitchen.baked");
    public static final ChlorisRegistry.Entry<SoundEvent> KITCHEN_COMPANY = sound("kitchen.company");

    private ChlorisSounds() {
    }

    private static ChlorisRegistry.Entry<SoundEvent> sound(String path) {
        return ChlorisRegistry.add(Registries.SOUND_EVENT, path, ChlorisVersionBridge::sound);
    }

    /** Loads this class, its fields do the rest. */
    public static void add() {
    }
}
