/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The small rules of the other living plants, without the game.
 * In: plain numbers such as the time of day and a random roll. Out: the next level or yes and no.
 * INVARIANT: every level stays between 0 and its maximum, whatever goes in.
 */
package woldan.chloris.core;

public final class PlantRules {
    /** Pitcher: empty, quarter, half, full. Sundew: dry to dripping. Snap bloom: meals until it is satisfied. */
    public static final int FULL = 3;
    /** Dew bell: empty, some, full. */
    public static final int BELL_FULL = 2;
    public static final int FOLD_TICKS = 140;
    public static final int RING_TICKS = 30;
    public static final int SATED_TICKS = 60;
    private static final long DAY = 24000L;

    private PlantRules() {
    }

    private static long hour(long time) {
        return Math.floorMod(time, DAY);
    }

    /** From dusk until shortly before dawn. */
    public static boolean night(long time) {
        long hour = hour(time);
        return hour >= 12500 && hour < 23300;
    }

    /** The hours in which dew falls, around sunrise. */
    public static boolean dewy(long time) {
        long hour = hour(time);
        return hour >= 22500 || hour < 2500;
    }

    /** Fluid of a pitcher after a random tick: rain always adds some, its own nectar only one time out of six. */
    public static int pitcher(int level, boolean rain, double roll) {
        return Math.min(FULL, Math.max(0, level) + (rain || roll < 1.0 / 6.0 ? 1 : 0));
    }

    public static int bell(int level, boolean rain, long time) {
        return Math.min(BELL_FULL, Math.max(0, level) + (rain || dewy(time) ? 1 : 0));
    }

    /** Resin of a sundew after a random tick. */
    public static int sundew(int level, double roll) {
        return Math.min(FULL, Math.max(0, level) + (roll < 0.25 ? 1 : 0));
    }

    /** 1 for blue, -1 for pink, 0 leaves the flower as it is. Counts of blocks around the roots go in. */
    public static int hydrangea(int acidic, int alkaline) {
        return Integer.compare(acidic, alkaline);
    }
}
