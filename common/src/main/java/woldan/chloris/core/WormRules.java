/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The numbers of worm soil: how long it lasts, how much it speeds up growth and what a harvest brings.
 * In: counts, settings and rolls from 0 to 1. Out: decisions for world/WormSoil.
 * INVARIANT: the work of one step depends on the boosts that are due, never on the number of soils.
 * INVARIANT: soil never stays fertile for longer than the cap from now, however many worms it gets.
 */
package woldan.chloris.core;

public final class WormRules {
    /** Ticks between two steps of a world. */
    public static final int STEP = 20;
    /** Blocks of a chunk section, of which the game picks randomTickSpeed per tick. */
    private static final double SECTION = 4096.0;
    /** Share of the drying ticks that farmland with worms shrugs off. */
    public static final double KEEPS_WATER = 0.75;
    /** How long a worm wriggles before it is below. */
    public static final int DIVE_TICKS = 30;

    private WormRules() {
    }

    /** Extra random ticks for a group of soils in one step, so growth is multiplier times as fast on average. */
    public static int boosts(int soils, double multiplier, int tickSpeed, double roll) {
        double due = Math.max(0, soils) * Math.max(0.0, multiplier - 1.0) * Math.max(0, tickSpeed) * STEP / SECTION;
        // A silly tick speed must not turn into a silly amount of work
        due = Math.min(due, soils * 2.0);
        int whole = (int) due;
        return whole + (roll < due - whole ? 1 : 0);
    }

    /** The new end of the fertile time after one more worm. */
    public static long feed(long now, long end, long perWorm, long cap) {
        return Math.min(Math.max(now, end) + perWorm, now + cap);
    }

    /** Whether one more worm would still help, a worm for less than a tenth of its time stays in the hand. */
    public static boolean hungry(long now, long end, long perWorm, long cap) {
        return feed(now, end, perWorm, cap) - Math.max(now, end) >= Math.max(1, perWorm / 10);
    }

    public static boolean keepsWater(double roll) {
        return roll < KEEPS_WATER;
    }

    /** Only a grown crop gives more. Otherwise planting and breaking would multiply seeds. */
    public static boolean ripe(int age, int oldest) {
        return oldest > 0 && age >= oldest;
    }

    /** Chance of a worm when soil is tilled or dug, better in the rain and with Fortune. */
    public static double wormChance(double base, boolean raining, int fortune) {
        return Math.min(1.0, base * (raining ? 2.0 : 1.0) * (1.0 + 0.5 * Math.max(0, fortune)));
    }
}
