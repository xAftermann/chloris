/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The list of all plants of Chloris, the only one there is.
 * In: nothing. Out: path, kind of block, soil, light and pollen color of each plant.
 * ChlorisBlocks makes a block for every line, tools/generate_chloris_assets.py reads the lines with a regular expression.
 * INVARIANT: one plant per line in this very form, otherwise the generator does not find it.
 * INVARIANT: soil NAME is the block tag chloris:grows_on/<name>, except for WATER, CEILING and WALL.
 */
package woldan.chloris.core;

public enum Flora implements Growing {
    // Plains, meadows and flower forests
    LAVENDER("lavender", Kind.STAGED, Soil.GROUND),
    BLUEBELL("bluebell", Kind.FLOWER, Soil.GROUND),
    BLEEDING_HEART("bleeding_heart", Kind.FLOWER, Soil.GROUND),
    BLUE_HYDRANGEA("blue_hydrangea", Kind.HYDRANGEA, Soil.GROUND),
    PINK_HYDRANGEA("pink_hydrangea", Kind.HYDRANGEA, Soil.GROUND),
    WHITE_HYDRANGEA("white_hydrangea", Kind.HYDRANGEA, Soil.GROUND),
    HIBISCUS("hibiscus", Kind.FLOWER, Soil.GROUND),
    FOXGLOVE("foxglove", Kind.TALL, Soil.GROUND),
    CAMELLIA("camellia", Kind.FLOWER, Soil.GROUND),
    CRIMSON_DAHLIA("crimson_dahlia", Kind.FLOWER, Soil.GROUND),
    GOLDEN_DAHLIA("golden_dahlia", Kind.FLOWER, Soil.GROUND),
    MARIGOLD("marigold", Kind.FLOWER, Soil.GROUND),
    WILD_CHAMOMILE("wild_chamomile", Kind.FLOWER, Soil.GROUND),
    FOUR_LEAF_CLOVER("four_leaf_clover", Kind.CARPET, Soil.GROUND),
    JASMINE("jasmine", Kind.FLOWER, Soil.GROUND),

    // Forest and taiga
    LILY_OF_THE_SHADOW("lily_of_the_shadow", Kind.FLOWER, Soil.GROUND),
    BLACK_ROSE("black_rose", Kind.FLOWER, Soil.GROUND),
    WOODLAND_VIOLET("woodland_violet", Kind.FLOWER, Soil.GROUND),
    AUTUMN_HEATHER("autumn_heather", Kind.FLOWER, Soil.GROUND),
    FERN_BLOSSOM("fern_blossom", Kind.FLOWER, Soil.GROUND),

    // Mountains and snow
    EDELWEISS("edelweiss", Kind.FLOWER, Soil.ALPINE),
    ALPINE_GENTIAN("alpine_gentian", Kind.FLOWER, Soil.ALPINE),
    SNOWDROP("snowdrop", Kind.FLOWER, Soil.ALPINE),

    // Desert, badlands and savanna
    PRICKLY_PEAR("prickly_pear", Kind.PRICKLY_PEAR, Soil.ARID),
    DESERT_ROSE("desert_rose", Kind.FLOWER, Soil.ARID),
    SUN_MARIGOLD("sun_marigold", Kind.FLOWER, Soil.ARID),
    SAVANNA_FLAME_LILY("savanna_flame_lily", Kind.FLOWER, Soil.ARID),

    // On and beside water
    GOLDEN_LOTUS("golden_lotus", Kind.LOTUS, Soil.WATER),
    PINK_WATER_LILY("pink_water_lily", Kind.LOTUS, Soil.WATER),
    CATTAIL("cattail", Kind.REED, Soil.SHORE),
    MARSH_IRIS("marsh_iris", Kind.FLOWER, Soil.SHORE),
    SEA_THRIFT("sea_thrift", Kind.FLOWER, Soil.SHORE),

    // Hanging and climbing
    PURPLE_WISTERIA("purple_wisteria", Kind.CURTAIN, Soil.CEILING),
    WHITE_WISTERIA("white_wisteria", Kind.CURTAIN, Soil.CEILING),
    PINK_WISTERIA("pink_wisteria", Kind.CURTAIN, Soil.CEILING),
    FLOWERING_IVY("flowering_ivy", Kind.IVY, Soil.WALL),

    // Rare and glowing
    MOONBLOOM("moonbloom", Kind.MOONBLOOM, Soil.GROUND, 9, 0xBFEFFF),
    GHOST_ORCHID("ghost_orchid", Kind.FLOWER, Soil.CAVE, 3, 0xEFE6FF),
    SUNBURST_HELICONIA("sunburst_heliconia", Kind.TALL, Soil.GROUND),
    AMBER_LANTERN("amber_lantern", Kind.CURTAIN, Soil.CEILING, 11, 0xFFC45A),
    FROST_PETAL("frost_petal", Kind.FLOWER, Soil.ALPINE, 4, 0xCFF4FF),
    STARLIGHT_DEWDROP("starlight_dewdrop", Kind.FLOWER, Soil.CAVE, 7, 0xFFF3C4),
    ABYSSAL_BLOSSOM("abyssal_blossom", Kind.FLOWER, Soil.CAVE, 6, 0xB04CFF),
    VOID_ORCHID("void_orchid", Kind.FLOWER, Soil.END, 6, 0xE06BFF),
    CINDER_BLOOM("cinder_bloom", Kind.FLOWER, Soil.NETHER, 6, 0xFF8A3C),

    // Hybrids, only pollination makes them
    ROYAL_INDIGO_ROSE("royal_indigo_rose", Kind.FLOWER, Soil.GROUND),
    SOLARIS_ORCHID("solaris_orchid", Kind.FLOWER, Soil.GROUND, 5, 0xFFD65C),
    PRISM_HYDRANGEA("prism_hydrangea", Kind.FLOWER, Soil.GROUND, 0, 0xFFC8F0),
    GILDED_LOTUS("gilded_lotus", Kind.LOTUS, Soil.WATER, 5, 0xFFE08A),

    // Carnivorous and touchy
    VENUS_FLYTRAP("venus_flytrap", Kind.FLYTRAP, Soil.GROUND),
    PITCHER_PLANT("pitcher_plant", Kind.PITCHER, Soil.GROUND),
    SUNDEW("sundew", Kind.SUNDEW, Soil.GROUND),
    GIANT_SNAP_BLOOM("giant_snap_bloom", Kind.SNAP_BLOOM, Soil.GROUND),
    TOUCH_ME_NOT("touch_me_not", Kind.MIMOSA, Soil.GROUND),
    POLLEN_PUFF("pollen_puff", Kind.PUFF, Soil.GROUND),
    DEW_BELL("dew_bell", Kind.BELL, Soil.GROUND);

    /** Which class of block a plant is. */
    public enum Kind {
        FLOWER, STAGED, HYDRANGEA, CARPET, TALL, REED, LOTUS, CURTAIN, IVY, MOONBLOOM, PRICKLY_PEAR,
        FLYTRAP, PITCHER, SUNDEW, SNAP_BLOOM, MIMOSA, PUFF, BELL
    }

    public enum Soil {
        GROUND, ALPINE, ARID, SHORE, CAVE, NETHER, END, WATER, CEILING, WALL
    }

    public final String path;
    public final Kind kind;
    public final Soil soil;
    /** 0 to 15, the light of the open bloom. */
    public final int light;
    /** Color of the pollen that drifts from it, -1 for none. */
    public final int pollen;

    Flora(String path, Kind kind, Soil soil) {
        this(path, kind, soil, 0, -1);
    }

    Flora(String path, Kind kind, Soil soil, int light, int pollen) {
        this.path = path;
        this.kind = kind;
        this.soil = soil;
        this.light = light;
        this.pollen = pollen;
    }

    @Override
    public String blockPath() {
        return path;
    }

    /** Plants that stand on the ground fit into a pot, only the giant one is too large. */
    public boolean potted() {
        return soil != Soil.WATER && soil != Soil.CEILING && soil != Soil.WALL && kind != Kind.SNAP_BLOOM
                && kind != Kind.CARPET;
    }

    public boolean hybrid() {
        return this == ROYAL_INDIGO_ROSE || this == SOLARIS_ORCHID || this == PRISM_HYDRANGEA || this == GILDED_LOTUS;
    }
}
