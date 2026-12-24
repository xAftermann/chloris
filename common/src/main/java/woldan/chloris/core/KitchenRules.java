/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The numbers of the kitchen: how a table is laid, how long things take and what the samovar and the cezve hold.
 * In: states and places as plain numbers. Out: the next state, the nearest plate.
 * INVARIANT: the fill numbers are those of tools/kitchenart.py, both change together.
 * INVARIANT: four bites of ten ticks, a meal at the table takes as long as one from the hand.
 */
package woldan.chloris.core;

public final class KitchenRules {
    public static final int SEATS = 4;
    public static final int BITES = 4;
    public static final int BITE_TICKS = 10;
    /** So long a plate with a bite missing waits for the one who began it. */
    public static final int PATIENCE = 100;
    /** Who ate within this time at one table has eaten together. */
    public static final int COMPANY = 1200;
    public static final int COMPANY_SECONDS = 180;

    /** Ticks in the stone oven, the same as in a furnace but four at once. */
    public static final int BAKING = 200;
    /** So long one piece of wood burns in the stone oven. */
    public static final int FIRE = 2400;

    /** 0 empty, 1 water, 2 water above the fire, 3 the tea draws, 4 to 9 six glasses down to one. */
    public static final int SAMOVAR_WATER = 1;
    public static final int SAMOVAR_FIRE = 2;
    public static final int SAMOVAR_DRAWS = 3;
    public static final int SAMOVAR_FULL = 4;
    public static final int SAMOVAR_LAST = 9;
    public static final int DRAWING = 200;

    /** 0 empty, 1 water, 2 coffee and water, 3 two foamy cups, 4 one cup. */
    public static final int CEZVE_WATER = 1;
    public static final int CEZVE_COFFEE = 2;
    public static final int CEZVE_FOAM = 3;
    public static final int CEZVE_LAST = 4;
    /** The cezve looks at the fire this often, one in so many times it foams. */
    public static final int GLANCE = 20;
    public static final int FOAMING = 4;

    private KitchenRules() {
    }

    /** Glasses of tea in the samovar. */
    public static int glasses(int fill) {
        return fill < SAMOVAR_FULL ? 0 : SAMOVAR_LAST + 1 - fill;
    }

    /** Cups of coffee in the cezve. */
    public static int cups(int fill) {
        return fill < CEZVE_FOAM ? 0 : CEZVE_LAST + 1 - fill;
    }

    /** What is left once something was poured out, last is the number with one portion. */
    public static int poured(int fill, int last) {
        return fill >= last ? 0 : fill + 1;
    }

    /** Whether a plate lies to the east, seen from the middle. */
    public static int seatX(int seat) {
        return seat % 2 == 0 ? -1 : 1;
    }

    public static int seatZ(int seat) {
        return seat < 2 ? -1 : 1;
    }

    /** All plates, the nearest to a place first. x and z are seen from the middle of the table. */
    public static int[] nearest(double x, double z) {
        return java.util.stream.IntStream.range(0, SEATS).boxed()
                .sorted(java.util.Comparator.comparingDouble(seat -> -(seatX(seat) * x + seatZ(seat) * z))).mapToInt(Integer::intValue).toArray();
    }

    /** The bites of all plates in one number, three bits for each. */
    public static int bites(int packed, int seat) {
        return packed >> seat * 3 & 7;
    }

    public static int withBites(int packed, int seat, int bites) {
        return packed & ~(7 << seat * 3) | bites << seat * 3;
    }
}
