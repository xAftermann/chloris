/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The one list of small animals a net can catch.
 * In: nothing. Out: path of the item, order and number of the variant.
 * INVARIANT: the place in this list plus one is the state "insect" of the jar in saved worlds, new ones go to the end.
 * INVARIANT: tools/generate_chloris_assets.py reads these lines, every entry stays on one line.
 */
package woldan.chloris.core;

public enum Insect {
    FLY("fly", Order.FLY),

    MONARCH_BUTTERFLY("monarch_butterfly", Order.BUTTERFLY),
    BLUE_MORPHO("blue_morpho", Order.BUTTERFLY),
    SWALLOWTAIL("swallowtail", Order.BUTTERFLY),
    CABBAGE_WHITE("cabbage_white", Order.BUTTERFLY),
    BRIMSTONE_BUTTERFLY("brimstone_butterfly", Order.BUTTERFLY),
    PEACOCK_BUTTERFLY("peacock_butterfly", Order.BUTTERFLY),
    RED_ADMIRAL("red_admiral", Order.BUTTERFLY),
    MALACHITE_BUTTERFLY("malachite_butterfly", Order.BUTTERFLY),
    SUNSET_BUTTERFLY("sunset_butterfly", Order.BUTTERFLY),

    LUNA_MOTH("luna_moth", Order.MOTH),
    EMBER_MOTH("ember_moth", Order.MOTH),
    STARRY_MOTH("starry_moth", Order.MOTH);

    public enum Order {
        FLY, BUTTERFLY, MOTH;

        public int count() {
            int count = 0;
            for (Insect insect : Insect.values()) {
                count += insect.order == this ? 1 : 0;
            }
            return count;
        }

        /** The insect with this number in its order. Numbers from broken saves wrap around. */
        public Insect get(int variant) {
            int left = Math.floorMod(variant, count());
            for (Insect insect : Insect.values()) {
                if (insect.order == this && left-- == 0) {
                    return insect;
                }
            }
            throw new IllegalStateException("No insect in " + this);
        }
    }

    public final String path;
    public final Order order;

    Insect(String path, Order order) {
        this.path = path;
        this.order = order;
    }

    /** The number among those of the same order. */
    public int variant() {
        int variant = 0;
        for (Insect insect : values()) {
            if (insect == this) {
                break;
            }
            variant += insect.order == order ? 1 : 0;
        }
        return variant;
    }

    /** Whether it is out and about. Flies and butterflies by day, moths by night, nobody in the rain. */
    public static boolean active(Order order, long dayTime, boolean raining) {
        return !raining && (order == Order.MOTH) == PlantRules.night(dayTime);
    }
}
