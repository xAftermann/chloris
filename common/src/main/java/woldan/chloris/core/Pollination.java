/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * What a pollinator brings about when it moves from one flower to the next.
 * In: the flower it sits on, the flowers around and rolls from 0 to 1. Out: a hybrid, a seedling or nothing.
 * INVARIANT: this is the only way to a hybrid. Hybrids never spread and never appear in WildFlora.
 * INVARIANT: a meadow cannot grow without end, CROWD flowers of one kind close together stop the spreading.
 */
package woldan.chloris.core;

import java.util.Collection;

public final class Pollination {
    /** How far apart two parents may stand, sideways and in height. */
    public static final int REACH = 2;
    public static final int REACH_UP = 1;
    /** Flowers of one kind within CROWD_REACH blocks after which it stops spreading. */
    public static final int CROWD = 6;
    public static final int CROWD_REACH = 4;

    private Pollination() {
    }

    /** The child of two flowers in either order, null when they do not fit. */
    public static Flora hybrid(Flora one, Flora other) {
        if (pair(one, other, Flora.BLACK_ROSE, Flora.BLUEBELL)) {
            return Flora.ROYAL_INDIGO_ROSE;
        } else if (pair(one, other, Flora.GHOST_ORCHID, Flora.SUN_MARIGOLD)) {
            return Flora.SOLARIS_ORCHID;
        } else if (pair(one, other, Flora.BLUE_HYDRANGEA, Flora.PINK_HYDRANGEA)) {
            return Flora.PRISM_HYDRANGEA;
        } else if (pair(one, other, Flora.GOLDEN_LOTUS, Flora.PINK_WATER_LILY)) {
            return Flora.GILDED_LOTUS;
        }
        return null;
    }

    private static boolean pair(Flora one, Flora other, Flora first, Flora second) {
        return one == first && other == second || one == second && other == first;
    }

    /** Common flowers sow themselves. Glowing, carnivorous, climbing and hybrid plants have to be found or bred. */
    public static boolean spreads(Flora flora) {
        return flora.light == 0 && !flora.hybrid() && switch (flora.kind) {
            case FLOWER, STAGED, HYDRANGEA, CARPET, TALL, LOTUS -> true;
            default -> false;
        };
    }

    /** What grows after a visit, null for nothing. near holds every other flower in reach, crowd counts the visited kind. */
    public static Flora visit(Flora visited, Collection<Flora> near, int crowd, double hybridRoll, double hybridChance,
            double spreadRoll, double spreadChance) {
        if (hybridRoll < hybridChance) {
            for (Flora other : near) {
                Flora child = hybrid(visited, other);
                if (child != null) {
                    return child;
                }
            }
        }
        return spreads(visited) && crowd < CROWD && spreadRoll < spreadChance ? visited : null;
    }
}
