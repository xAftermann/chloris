/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Where the plants grow in new chunks and how often.
 * In: a random number and the weights of the config. Out: how many patches of a plant a chunk gets.
 * world.WildFloraFeature walks through ALL once per chunk.
 * INVARIANT: habitat NAME is the biome tag chloris:habitat/<name>. A biome may be in several of them.
 * INVARIANT: spread stays below 8, a feature may only write 16 blocks beyond its own chunk.
 * INVARIANT: hybrids are never in this list.
 */
package woldan.chloris.core;

import java.util.List;

public final class WildFlora {
    public enum Habitat {
        MEADOW, FOREST, TAIGA, DARK_FOREST, ALPINE, DESERT, SAVANNA, WETLAND, SWAMP, BEACH, JUNGLE, CANOPY,
        LUSH_CAVES, DEEP_DARK, NETHER_FOREST, END
    }

    /** The weight in chloris_common.json a plant follows. */
    public enum Group {
        MEADOW(ChlorisConfig.Worldgen.MEADOW), FOREST(ChlorisConfig.Worldgen.FOREST),
        ALPINE(ChlorisConfig.Worldgen.ALPINE), ARID(ChlorisConfig.Worldgen.ARID),
        AQUATIC(ChlorisConfig.Worldgen.AQUATIC), HANGING(ChlorisConfig.Worldgen.HANGING),
        EXOTIC(ChlorisConfig.Worldgen.EXOTIC), CARNIVOROUS(ChlorisConfig.Worldgen.CARNIVOROUS),
        CROPS(ChlorisConfig.Worldgen.CROPS);

        private final ConfigFile.Number weight;

        Group(ConfigFile.Number weight) {
            this.weight = weight;
        }
    }

    /** How a place for the plant is found. */
    public enum Place {
        GROUND, WATER, SHALLOW, HANGING, WALL, FLOOR, CEILING
    }

    /** One plant in one habitat: patches per chunk, tries per patch and how far a patch reaches. */
    public record Wild(Growing plant, Habitat habitat, Group group, double perChunk, int tries, int spread, Place place) {
        /** roll goes from 0 to 1. A weight of 2 means twice as many patches, 0 means none. */
        public int patches(double roll) {
            double wanted = perChunk * group.weight.get();
            int sure = (int) wanted;
            return sure + (roll < wanted - sure ? 1 : 0);
        }
    }

    public static final List<Wild> ALL = List.of(
            new Wild(Flora.LAVENDER, Habitat.MEADOW, Group.MEADOW, 0.07, 20, 6, Place.GROUND),
            new Wild(Flora.BLUEBELL, Habitat.MEADOW, Group.MEADOW, 0.06, 20, 6, Place.GROUND),
            new Wild(Flora.BLEEDING_HEART, Habitat.MEADOW, Group.MEADOW, 0.035, 10, 6, Place.GROUND),
            new Wild(Flora.BLUE_HYDRANGEA, Habitat.MEADOW, Group.MEADOW, 0.02, 10, 6, Place.GROUND),
            new Wild(Flora.PINK_HYDRANGEA, Habitat.MEADOW, Group.MEADOW, 0.02, 10, 6, Place.GROUND),
            new Wild(Flora.WHITE_HYDRANGEA, Habitat.MEADOW, Group.MEADOW, 0.02, 10, 6, Place.GROUND),
            new Wild(Flora.FOXGLOVE, Habitat.MEADOW, Group.MEADOW, 0.045, 10, 5, Place.GROUND),
            new Wild(Flora.CAMELLIA, Habitat.MEADOW, Group.MEADOW, 0.03, 10, 6, Place.GROUND),
            new Wild(Flora.CRIMSON_DAHLIA, Habitat.MEADOW, Group.MEADOW, 0.035, 10, 6, Place.GROUND),
            new Wild(Flora.GOLDEN_DAHLIA, Habitat.MEADOW, Group.MEADOW, 0.035, 10, 6, Place.GROUND),
            new Wild(Flora.MARIGOLD, Habitat.MEADOW, Group.MEADOW, 0.05, 10, 6, Place.GROUND),
            new Wild(Flora.WILD_CHAMOMILE, Habitat.MEADOW, Group.MEADOW, 0.07, 20, 6, Place.GROUND),
            new Wild(Flora.FOUR_LEAF_CLOVER, Habitat.MEADOW, Group.MEADOW, 0.05, 20, 6, Place.GROUND),
            new Wild(Flora.JASMINE, Habitat.MEADOW, Group.MEADOW, 0.03, 10, 6, Place.GROUND),
            new Wild(Flora.POLLEN_PUFF, Habitat.MEADOW, Group.CARNIVOROUS, 0.02, 5, 5, Place.GROUND),
            new Wild(Flora.DEW_BELL, Habitat.MEADOW, Group.CARNIVOROUS, 0.02, 5, 5, Place.GROUND),
            new Wild(Flora.MOONBLOOM, Habitat.MEADOW, Group.EXOTIC, 0.025, 6, 5, Place.GROUND),
            new Wild(Flora.STARLIGHT_DEWDROP, Habitat.MEADOW, Group.EXOTIC, 0.003, 2, 3, Place.GROUND),
            new Wild(Flora.BLUEBELL, Habitat.FOREST, Group.FOREST, 0.05, 22, 6, Place.GROUND),
            new Wild(Flora.WOODLAND_VIOLET, Habitat.FOREST, Group.FOREST, 0.09, 14, 6, Place.GROUND),
            new Wild(Flora.FERN_BLOSSOM, Habitat.FOREST, Group.FOREST, 0.07, 10, 6, Place.GROUND),
            new Wild(Flora.BLEEDING_HEART, Habitat.FOREST, Group.FOREST, 0.03, 8, 5, Place.GROUND),
            new Wild(Flora.FOXGLOVE, Habitat.FOREST, Group.FOREST, 0.04, 8, 5, Place.GROUND),
            new Wild(Flora.DEW_BELL, Habitat.FOREST, Group.CARNIVOROUS, 0.015, 5, 5, Place.GROUND),
            new Wild(Flora.AUTUMN_HEATHER, Habitat.TAIGA, Group.FOREST, 0.1, 18, 6, Place.GROUND),
            new Wild(Flora.FERN_BLOSSOM, Habitat.TAIGA, Group.FOREST, 0.06, 10, 6, Place.GROUND),
            new Wild(Flora.WOODLAND_VIOLET, Habitat.TAIGA, Group.FOREST, 0.04, 10, 6, Place.GROUND),
            new Wild(Flora.LILY_OF_THE_SHADOW, Habitat.DARK_FOREST, Group.FOREST, 0.14, 14, 6, Place.GROUND),
            new Wild(Flora.BLACK_ROSE, Habitat.DARK_FOREST, Group.FOREST, 0.03, 5, 4, Place.GROUND),
            new Wild(Flora.WOODLAND_VIOLET, Habitat.DARK_FOREST, Group.FOREST, 0.05, 10, 6, Place.GROUND),
            new Wild(Flora.EDELWEISS, Habitat.ALPINE, Group.ALPINE, 0.09, 10, 6, Place.GROUND),
            new Wild(Flora.ALPINE_GENTIAN, Habitat.ALPINE, Group.ALPINE, 0.08, 12, 6, Place.GROUND),
            new Wild(Flora.SNOWDROP, Habitat.ALPINE, Group.ALPINE, 0.1, 14, 6, Place.GROUND),
            new Wild(Flora.FROST_PETAL, Habitat.ALPINE, Group.EXOTIC, 0.02, 4, 4, Place.GROUND),
            new Wild(Flora.PRICKLY_PEAR, Habitat.DESERT, Group.ARID, 0.05, 6, 6, Place.GROUND),
            new Wild(Flora.DESERT_ROSE, Habitat.DESERT, Group.ARID, 0.05, 7, 6, Place.GROUND),
            new Wild(Flora.SUN_MARIGOLD, Habitat.DESERT, Group.ARID, 0.03, 8, 6, Place.GROUND),
            new Wild(Flora.SUN_MARIGOLD, Habitat.SAVANNA, Group.ARID, 0.08, 14, 6, Place.GROUND),
            new Wild(Flora.SAVANNA_FLAME_LILY, Habitat.SAVANNA, Group.ARID, 0.08, 10, 6, Place.GROUND),
            new Wild(Flora.GOLDEN_LOTUS, Habitat.WETLAND, Group.AQUATIC, 0.06, 8, 6, Place.WATER),
            new Wild(Flora.PINK_WATER_LILY, Habitat.WETLAND, Group.AQUATIC, 0.12, 12, 7, Place.WATER),
            new Wild(Flora.CATTAIL, Habitat.WETLAND, Group.AQUATIC, 0.35, 30, 6, Place.SHALLOW),
            new Wild(Flora.MARSH_IRIS, Habitat.WETLAND, Group.AQUATIC, 0.12, 12, 6, Place.GROUND),
            new Wild(Flora.VENUS_FLYTRAP, Habitat.SWAMP, Group.CARNIVOROUS, 0.06, 7, 5, Place.GROUND),
            new Wild(Flora.PITCHER_PLANT, Habitat.SWAMP, Group.CARNIVOROUS, 0.06, 7, 5, Place.GROUND),
            new Wild(Flora.SUNDEW, Habitat.SWAMP, Group.CARNIVOROUS, 0.07, 10, 5, Place.GROUND),
            new Wild(Flora.GIANT_SNAP_BLOOM, Habitat.SWAMP, Group.CARNIVOROUS, 0.012, 1, 4, Place.GROUND),
            new Wild(Flora.SEA_THRIFT, Habitat.BEACH, Group.AQUATIC, 0.14, 14, 6, Place.GROUND),
            new Wild(Flora.SUNBURST_HELICONIA, Habitat.JUNGLE, Group.EXOTIC, 0.16, 10, 6, Place.GROUND),
            new Wild(Flora.GHOST_ORCHID, Habitat.JUNGLE, Group.EXOTIC, 0.03, 4, 5, Place.GROUND),
            new Wild(Flora.HIBISCUS, Habitat.JUNGLE, Group.EXOTIC, 0.12, 9, 6, Place.GROUND),
            new Wild(Flora.TOUCH_ME_NOT, Habitat.JUNGLE, Group.CARNIVOROUS, 0.1, 14, 5, Place.GROUND),
            new Wild(Flora.PITCHER_PLANT, Habitat.JUNGLE, Group.CARNIVOROUS, 0.05, 6, 5, Place.GROUND),
            new Wild(Flora.GIANT_SNAP_BLOOM, Habitat.JUNGLE, Group.CARNIVOROUS, 0.012, 1, 4, Place.GROUND),
            new Wild(Flora.AMBER_LANTERN, Habitat.JUNGLE, Group.EXOTIC, 0.1, 6, 6, Place.HANGING),
            new Wild(Flora.PURPLE_WISTERIA, Habitat.CANOPY, Group.HANGING, 0.05, 14, 5, Place.HANGING),
            new Wild(Flora.WHITE_WISTERIA, Habitat.CANOPY, Group.HANGING, 0.03, 14, 5, Place.HANGING),
            new Wild(Flora.PINK_WISTERIA, Habitat.CANOPY, Group.HANGING, 0.03, 14, 5, Place.HANGING),
            new Wild(Flora.FLOWERING_IVY, Habitat.CANOPY, Group.HANGING, 0.08, 24, 5, Place.WALL),
            new Wild(Flora.GHOST_ORCHID, Habitat.LUSH_CAVES, Group.EXOTIC, 0.6, 8, 5, Place.FLOOR),
            new Wild(Flora.AMBER_LANTERN, Habitat.LUSH_CAVES, Group.EXOTIC, 2.0, 10, 5, Place.CEILING),
            new Wild(Flora.STARLIGHT_DEWDROP, Habitat.LUSH_CAVES, Group.EXOTIC, 0.12, 3, 3, Place.FLOOR),
            new Wild(Flora.ABYSSAL_BLOSSOM, Habitat.DEEP_DARK, Group.EXOTIC, 0.7, 5, 5, Place.FLOOR),
            new Wild(Flora.VOID_ORCHID, Habitat.END, Group.EXOTIC, 0.1, 6, 6, Place.GROUND),
            new Wild(Flora.CINDER_BLOOM, Habitat.NETHER_FOREST, Group.EXOTIC, 0.8, 6, 6, Place.FLOOR),
            // Ripe crops, the first seeds of a garden
            new Wild(Crop.STRAWBERRY, Habitat.MEADOW, Group.CROPS, 0.02, 7, 4, Place.GROUND),
            new Wild(Crop.STRAWBERRY, Habitat.FOREST, Group.CROPS, 0.02, 7, 4, Place.GROUND),
            new Wild(Crop.BLUEBERRY, Habitat.TAIGA, Group.CROPS, 0.03, 6, 4, Place.GROUND),
            new Wild(Crop.BLUEBERRY, Habitat.FOREST, Group.CROPS, 0.012, 5, 4, Place.GROUND),
            new Wild(Crop.BLACKBERRY, Habitat.DARK_FOREST, Group.CROPS, 0.04, 6, 4, Place.GROUND),
            new Wild(Crop.BLACKBERRY, Habitat.FOREST, Group.CROPS, 0.012, 5, 4, Place.GROUND),
            new Wild(Crop.SWEET_FIG, Habitat.SAVANNA, Group.CROPS, 0.03, 3, 5, Place.GROUND),
            new Wild(Crop.SUN_TOMATO, Habitat.SAVANNA, Group.CROPS, 0.02, 5, 4, Place.GROUND),
            new Wild(Crop.SUN_TOMATO, Habitat.MEADOW, Group.CROPS, 0.008, 4, 4, Place.GROUND),
            new Wild(Crop.LOTUS_ROOT, Habitat.WETLAND, Group.CROPS, 0.06, 10, 5, Place.SHALLOW),
            new Wild(Crop.VANILLA, Habitat.JUNGLE, Group.CROPS, 0.05, 4, 4, Place.GROUND),
            new Wild(Crop.DRAGONFRUIT, Habitat.DESERT, Group.CROPS, 0.008, 2, 4, Place.GROUND),
            new Wild(Crop.STARFRUIT, Habitat.JUNGLE, Group.CROPS, 0.012, 2, 4, Place.GROUND),
            new Wild(Crop.LENTIL, Habitat.SAVANNA, Group.CROPS, 0.016, 7, 5, Place.GROUND),
            new Wild(Crop.LENTIL, Habitat.MEADOW, Group.CROPS, 0.008, 6, 5, Place.GROUND),
            new Wild(Crop.CHICKPEA, Habitat.SAVANNA, Group.CROPS, 0.016, 7, 5, Place.GROUND),
            new Wild(Crop.CHICKPEA, Habitat.MEADOW, Group.CROPS, 0.008, 6, 5, Place.GROUND),
            new Wild(Crop.RED_PEPPER, Habitat.SAVANNA, Group.CROPS, 0.012, 4, 4, Place.GROUND),
            new Wild(Crop.RED_PEPPER, Habitat.JUNGLE, Group.CROPS, 0.016, 4, 4, Place.GROUND),
            new Wild(Crop.ONION, Habitat.MEADOW, Group.CROPS, 0.014, 6, 4, Place.GROUND),
            new Wild(Crop.ONION, Habitat.FOREST, Group.CROPS, 0.008, 5, 4, Place.GROUND),
            new Wild(Crop.MINT, Habitat.WETLAND, Group.CROPS, 0.03, 9, 4, Place.GROUND),
            new Wild(Crop.MINT, Habitat.FOREST, Group.CROPS, 0.01, 7, 4, Place.GROUND),
            new Wild(Crop.SESAME, Habitat.SAVANNA, Group.CROPS, 0.014, 6, 4, Place.GROUND),
            new Wild(Crop.TEA, Habitat.JUNGLE, Group.CROPS, 0.02, 5, 5, Place.GROUND),
            new Wild(Crop.TEA, Habitat.TAIGA, Group.CROPS, 0.01, 4, 5, Place.GROUND),
            new Wild(Crop.COFFEE, Habitat.JUNGLE, Group.CROPS, 0.02, 4, 5, Place.GROUND),
            new Wild(Crop.PISTACHIO, Habitat.SAVANNA, Group.CROPS, 0.016, 3, 5, Place.GROUND));

    private WildFlora() {
    }
}
