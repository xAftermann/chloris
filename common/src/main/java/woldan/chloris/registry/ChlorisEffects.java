/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The effect of every line in core/Comfort.
 * In: Comfort. Out: entries in ChlorisRegistry, of() for dishes.
 * INVARIANT: every path has a picture in textures/mob_effect and a name in both languages.
 */
package woldan.chloris.registry;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import woldan.chloris.core.Comfort;
import woldan.chloris.platform.EffectBase;

public final class ChlorisEffects {
    private static final Map<Comfort, ChlorisRegistry.Entry<MobEffect>> EFFECTS = new EnumMap<>(Comfort.class);

    private ChlorisEffects() {
    }

    public static void add() {
        for (Comfort comfort : Comfort.values()) {
            EFFECTS.put(comfort, ChlorisRegistry.add(Registries.MOB_EFFECT, comfort.path, key -> new EffectBase(comfort)));
        }
    }

    public static MobEffect of(Comfort comfort) {
        return EFFECTS.get(comfort).get();
    }
}
