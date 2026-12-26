/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Colors of food: lighter, darker, mixed, and the ones that matter in the picture of an item.
 * In: colors as 0xRRGGBB and 16x16 pictures. Out: colors as 0xFFRRGGBB, numbers that belong to a place.
 * INVARIANT: the same place always gives the same number, so nothing flickers from frame to frame.
 */
package woldan.chloris.core;

public final class Tone {
    private Tone() {
    }

    /** A number from 0 to 1 that belongs to a place. */
    public static double chance(int x, int z, int salt) {
        int h = x * 374761393 + z * 668265263 + salt * 1274126177;
        h = (h ^ h >>> 13) * 1103515245;
        return ((h ^ h >>> 16) & 0xFFFF) / 65535.0;
    }

    public static int shade(int rgb, double by) {
        int out = 0xFF;
        for (int shift = 16; shift >= 0; shift -= 8) {
            out = out << 8 | (int) Math.min(255, Math.max(0, Math.round((rgb >> shift & 255) * by)));
        }
        return out;
    }

    public static int mix(int one, int two, double share) {
        int out = 0xFF;
        for (int shift = 16; shift >= 0; shift -= 8) {
            out = out << 8 | (int) Math.round((one >> shift & 255) * (1 - share) + (two >> shift & 255) * share);
        }
        return out;
    }

    public static double bright(int rgb) {
        return (0.30 * (rgb >> 16 & 255) + 0.59 * (rgb >> 8 & 255) + 0.11 * (rgb & 255)) / 255.0;
    }

    /** Up to six colors of a food in a bowl. Those of the empty bowl itself do not count, they are no food. */
    public static int[] colors(int[] picture, int[] vessel, int[] fallback) {
        java.util.Map<Integer, Integer> count = new java.util.TreeMap<>();
        for (int i = 0; i < 256; i++) {
            int c = picture[i];
            if (c >>> 24 >= 128 && bright(c) > 0.12 && !(vessel != null && known(vessel, c))) {
                count.merge(c | 0xFF000000, 1, Integer::sum);
            }
        }
        int all = count.values().stream().mapToInt(Integer::intValue).sum();
        if (all < 12) {
            return fallback;
        }
        // The dark line around a picture is no food either
        double light = count.entrySet().stream().mapToDouble(e -> bright(e.getKey()) * e.getValue()).sum() / all;
        count.keySet().removeIf(c -> bright(c) < light * 0.6);
        return count.entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue()).limit(6).mapToInt(java.util.Map.Entry::getKey).toArray();
    }

    private static boolean known(int[] vessel, int c) {
        for (int v : vessel) {
            if (v >>> 24 >= 128 && Math.abs((v >> 16 & 255) - (c >> 16 & 255)) + Math.abs((v >> 8 & 255) - (c >> 8 & 255)) + Math.abs((v & 255) - (c & 255)) < 30) {
                return true;
            }
        }
        return false;
    }
}
