/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The plants a farmer grows, one line each.
 * In: nothing. Out: paths, kind, food value and colors for registry/ChlorisCrops, the client and the tools.
 * INVARIANT: tools/generate_chloris_assets.py reads the lines of this table, keep one crop per line.
 * INVARIANT: growth has four steps, 0 to OLDEST, the last one is ripe.
 * INVARIANT: a crop whose seed has the name of its fruit is planted with the fruit itself.
 */
package woldan.chloris.core;

public enum Crop implements Growing {
    STRAWBERRY("strawberry_plant", Kind.FIELD, "strawberry", "strawberry", 2, 0.4F, 0xE8283C, 0xFFC4B8),
    BLUEBERRY("blueberry_bush", Kind.BUSH, "blueberry", "blueberry", 2, 0.3F, 0x4458C8, 0x8A5CC0),
    BLACKBERRY("blackberry_bush", Kind.THORNY, "blackberry", "blackberry", 2, 0.3F, 0x4A1E56, 0xA0306C),
    SWEET_FIG("fig_bush", Kind.BUSH, "sweet_fig", "sweet_fig_seeds", 4, 0.4F, 0x7A3A6E, 0xE8788A),
    SUN_TOMATO("sun_tomato_vine", Kind.FIELD, "sun_tomato", "sun_tomato_seeds", 3, 0.5F, 0xF08A1C, 0xFFD45A),
    LOTUS_ROOT("lotus_root_crop", Kind.WATER, "lotus_root", "lotus_root", 2, 0.5F, 0xEAD2AE, 0xB88A68),
    VANILLA("vanilla_vine", Kind.BUSH, "vanilla_pod", "vanilla_pod", 0, 0.0F, 0x5A3420, 0xF4E6B8),
    DRAGONFRUIT("dragonfruit_cactus", Kind.DESERT, "dragonfruit", "dragonfruit_seeds", 5, 0.5F, 0xE83A8C, 0xF8F0F4),
    STARFRUIT("starfruit_bush", Kind.BUSH, "starfruit", "starfruit_seeds", 4, 0.6F, 0xF4CC34, 0xFFF2A0),

    // For the Turkish kitchen
    LENTIL("lentil_plant", Kind.FIELD, "lentils", "lentils", 0, 0.0F, 0xD8702C, 0xF0A050),
    CHICKPEA("chickpea_plant", Kind.FIELD, "chickpeas", "chickpeas", 0, 0.0F, 0xE4C47C, 0xF6E4B4),
    RED_PEPPER("pepper_plant", Kind.FIELD, "red_pepper", "red_pepper_seeds", 2, 0.3F, 0xD8281C, 0xF89A60),
    ONION("onion_plant", Kind.FIELD, "onion", "onion", 1, 0.3F, 0xC88438, 0xF8F0E0),
    MINT("mint_plant", Kind.FIELD, "fresh_mint", "fresh_mint", 1, 0.1F, 0x3E9A4A, 0x9ADC8A),
    SESAME("sesame_plant", Kind.FIELD, "sesame", "sesame", 0, 0.0F, 0xF0DCA8, 0xFFF6DC),
    TEA("tea_bush", Kind.BUSH, "tea_leaves", "tea_leaves", 0, 0.0F, 0x5A9A3A, 0xA8D858),
    COFFEE("coffee_bush", Kind.BUSH, "coffee_beans", "coffee_beans", 0, 0.0F, 0xA8B070, 0xD8D8A0),
    PISTACHIO("pistachio_bush", Kind.BUSH, "pistachio", "pistachio", 2, 0.5F, 0xE0C8A0, 0x8AB84A);

    /** Where a crop grows and what it does. Bushes keep their branches when they are picked. */
    public enum Kind {
        FIELD, BUSH, THORNY, DESERT, WATER
    }

    public static final int OLDEST = 3;

    public final String block;
    public final Kind kind;
    public final String fruit;
    public final String seed;
    public final int nutrition;
    public final float saturation;
    /** Skin and flesh, the colors of the juice. */
    public final int skin;
    public final int flesh;

    Crop(String block, Kind kind, String fruit, String seed, int nutrition, float saturation, int skin, int flesh) {
        this.block = block;
        this.kind = kind;
        this.fruit = fruit;
        this.seed = seed;
        this.nutrition = nutrition;
        this.saturation = saturation;
        this.skin = skin;
        this.flesh = flesh;
    }

    @Override
    public String blockPath() {
        return block;
    }

    public boolean sowsItself() {
        return fruit.equals(seed);
    }

    /** A vanilla pod is a spice and lentils want a pot, nobody eats them raw. */
    public boolean edible() {
        return nutrition > 0;
    }

    /** The step a crop falls back to when it is picked by hand. */
    public int picked() {
        return kind == Kind.FIELD || kind == Kind.WATER ? 0 : 1;
    }

    /** One in so many random ticks brings the next step. Wet farmland is twice as good as plain soil. */
    public int patience(boolean wetField) {
        return wetField || kind == Kind.WATER ? 5 : 10;
    }

    /** The crop with this fruit, null for everything else. */
    public static Crop of(String fruit) {
        for (Crop crop : values()) {
            if (crop.fruit.equals(fruit)) {
                return crop;
            }
        }
        return null;
    }
}
