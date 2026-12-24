/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The tags the code of Chloris asks for. Their contents come from tools/generate_chloris_assets.py.
 * In: nothing. Out: keys.
 * INVARIANT: a list of blocks, items or creatures is always a tag, never a list in the code.
 */
package woldan.chloris.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import woldan.chloris.core.WildFlora;
import woldan.chloris.platform.ChlorisVersionBridge;

public final class ChlorisTags {
    public static final TagKey<Block> ACIDIC_SOIL = ChlorisVersionBridge.tag(Registries.BLOCK, "acidic_soil");
    public static final TagKey<Block> ALKALINE_SOIL = ChlorisVersionBridge.tag(Registries.BLOCK, "alkaline_soil");
    /** Plants outside of minecraft:crops that pollen and nutrients help along. */
    public static final TagKey<Block> POLLINATED = ChlorisVersionBridge.tag(Registries.BLOCK, "pollinated");
    public static final TagKey<EntityType<?>> INSECTS = ChlorisVersionBridge.tag(Registries.ENTITY_TYPE, "insects");
    public static final TagKey<Item> TRAP_FOOD = ChlorisVersionBridge.tag(Registries.ITEM, "trap_food");
    public static final TagKey<Item> SNAP_BLOOM_FOOD = ChlorisVersionBridge.tag(Registries.ITEM, "snap_bloom_food");
    public static final TagKey<Item> SNAP_BLOOM_GIFTS = ChlorisVersionBridge.tag(Registries.ITEM, "snap_bloom_gifts");

    /** Soils that take an earthworm. */
    public static final TagKey<Block> WORM_SOIL = ChlorisVersionBridge.tag(Registries.BLOCK, "worm_soil");
    /** Blocks in which a shovel finds earthworms. */
    public static final TagKey<Block> WORM_HOMES = ChlorisVersionBridge.tag(Registries.BLOCK, "worm_homes");
    /** Plants that grow by random ticks but not with bone meal, worms help them too. */
    public static final TagKey<Block> WORM_FED = ChlorisVersionBridge.tag(Registries.BLOCK, "worm_fed");
    /** Plants that eat flies. */
    public static final TagKey<Block> LURES = ChlorisVersionBridge.tag(Registries.BLOCK, "lures");
    public static final TagKey<Block> FLY_BAIT = ChlorisVersionBridge.tag(Registries.BLOCK, "fly_bait");
    public static final TagKey<Block> MOTH_LIGHTS = ChlorisVersionBridge.tag(Registries.BLOCK, "moth_lights");
    public static final TagKey<Biome> FLY_BIOMES = ChlorisVersionBridge.tag(Registries.BIOME, "flies");

    /** Blocks that heat a cezve, the ones with a lit state only while they burn. */
    public static final TagKey<Block> HOT_PLATES = ChlorisVersionBridge.tag(Registries.BLOCK, "hot_plates");
    /** Carries the heat of a hot plate up to a cezve. */
    public static final TagKey<Block> HOT_SAND = ChlorisVersionBridge.tag(Registries.BLOCK, "hot_sand");
    public static final TagKey<Item> OVEN_FUEL = ChlorisVersionBridge.tag(Registries.ITEM, "oven_fuel");
    /** Creatures whose company turns a meal into a shared one. */
    public static final TagKey<EntityType<?>> GUESTS = ChlorisVersionBridge.tag(Registries.ENTITY_TYPE, "guests");

    private ChlorisTags() {
    }

    public static TagKey<Biome> habitat(WildFlora.Habitat habitat) {
        return ChlorisVersionBridge.tag(Registries.BIOME, "habitat/" + habitat.name().toLowerCase(java.util.Locale.ROOT));
    }
}
