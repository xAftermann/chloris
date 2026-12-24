/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * A small landscape of colored columns: food, plate, bowl or spoon, seen from above.
 * In: the 16x16 picture of a food or a few of its colors. Out: height, color and the order in which every column is eaten.
 * INVARIANT: the same picture always gives the same lump, all chance comes from the place of a column.
 * INVARIANT: gone runs over the whole range from 0 to 1, so every bite takes a visible part and the last one the rest.
 */
package woldan.chloris.core;

import java.util.Arrays;

public final class Lump {
    public final int size;
    /** 0 is no column, the rest is opaque. Row 0 lies at the far side. */
    public final int[] color;
    public final double[] top;
    /** A column is eaten once this share of the meal is over. */
    public final double[] gone;

    public Lump(int size) {
        this.size = size;
        this.color = new int[size * size];
        this.top = new double[size * size];
        this.gone = new double[size * size];
    }

    /** A number from 0 to 1 that belongs to a place. */
    public static double chance(int x, int z, int salt) {
        int h = x * 374761393 + z * 668265263 + salt * 1274126177;
        h = (h ^ h >>> 13) * 1103515245;
        return ((h ^ h >>> 16) & 0xFFFF) / 65535.0;
    }

    /** Height of the surface, 0 where nothing is left. */
    public double height(int x, int z, double eaten) {
        if (x < 0 || z < 0 || x >= size || z >= size) {
            return 0.0;
        }
        int i = z * size + x;
        return color[i] == 0 || gone[i] <= eaten ? 0.0 : top[i];
    }

    public boolean empty() {
        return Arrays.stream(color).allMatch(c -> c == 0);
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

    /** The picture of a food, blown up: thin at the edge and thick in the middle. standing is bitten from above, otherwise from the near right. */
    public static Lump puff(int[] picture, double thick, boolean standing) {
        Lump lump = new Lump(16);
        for (int z = 0; z < 16; z++) {
            for (int x = 0; x < 16; x++) {
                int i = z * 16 + x;
                if (picture[i] >>> 24 < 128) {
                    continue;
                }
                double edge = 9.0;
                for (int b = -8; b <= 23; b++) {
                    for (int a = -8; a <= 23; a++) {
                        if (a < 0 || b < 0 || a > 15 || b > 15 || picture[b * 16 + a] >>> 24 < 128) {
                            edge = Math.min(edge, Math.hypot(a - x, b - z));
                        }
                    }
                }
                double round = 1.0 - Math.pow(1.0 - Math.min(1.0, edge / 5.0), 2.0);
                lump.top[i] = Math.max(1.0, Math.round(thick * round * 2.0) / 2.0);
                lump.color[i] = shade(inner(picture, x, z, edge), 0.96 + 0.08 * chance(x, z, 1));
            }
        }
        lump.order((x, z) -> standing ? z + 1.6 * Math.cos(x * 1.25) : 16 - z * 0.55 - x + 2.0 * chance(x, z, 2));
        return lump;
    }

    /** Pictures have a dark line around them. On a solid body it looks like dirt, so it takes the color next to it. */
    private static int inner(int[] picture, int x, int z, double edge) {
        int own = picture[z * 16 + x];
        if (edge > 1.5) {
            return own;
        }
        int best = 0;
        double near = 99.0;
        for (int b = Math.max(0, z - 2); b <= Math.min(15, z + 2); b++) {
            for (int a = Math.max(0, x - 2); a <= Math.min(15, x + 2); a++) {
                int other = picture[b * 16 + a];
                double far = Math.hypot(a - x, b - z) + Math.hypot(a - 7.5, b - 7.5) * 0.3;
                if (other >>> 24 >= 128 && bright(other) > bright(own) * 1.35 && far < near) {
                    near = far;
                    best = other;
                }
            }
        }
        return best == 0 ? own : mix(own, best, 0.7);
    }

    /** A round pile in the colors of the food. */
    public static Lump heap(int[] colors, double radius, double thick, int salt) {
        Lump lump = new Lump(16);
        for (int z = 0; z < 16; z++) {
            for (int x = 0; x < 16; x++) {
                double r = Math.hypot(x - 7.5, z - 7.5) / radius;
                if (r > 1.0) {
                    continue;
                }
                int i = z * 16 + x;
                // Pieces of two by two, single pixels would look like sand
                double one = chance(x / 2, z / 2, salt);
                lump.color[i] = shade(colors[(int) (one * 0.9999 * colors.length)], 0.92 + 0.16 * chance(x, z, salt + 1));
                lump.top[i] = Math.max(0.5, Math.round((thick * Math.sqrt(1.0 - r * r) + 1.4 * chance(x / 2, z / 2, salt + 2) - 0.4) * 2.0) / 2.0);
            }
        }
        lump.order((x, z) -> 16 - z * 0.55 - x + 2.0 * chance(x, z, 2));
        return lump;
    }

    private interface Order {
        double of(int x, int z);
    }

    /** Turns any order into even shares, so that every bite is as big as the others whatever the shape is. */
    private void order(Order order) {
        Integer[] cells = java.util.stream.IntStream.range(0, color.length).filter(i -> color[i] != 0).boxed().toArray(Integer[]::new);
        Arrays.sort(cells, java.util.Comparator.comparingDouble(i -> order.of(i % size, i / size)));
        for (int n = 0; n < cells.length; n++) {
            gone[cells[n]] = (n + 1.0) / cells.length;
        }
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
