/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Any food of any mod as a soft solid body, made of nothing but its item picture, and what lies in a bowl made of its colors.
 * In: the 16x16 colors of a picture. Out: a Mesh for every state of being eaten.
 * INVARIANT: the same picture always gives the same body, all chance comes from the place of a cell.
 * INVARIANT: gone runs over the whole range from 0 to 1, so every bite takes a visible part and the last one the rest.
 */
package woldan.chloris.core;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public final class SoftFood {
    /** The inside of foods whose skin has another color. The last word of a name that is known decides. */
    private static final Map<String, Integer> FLESH = new HashMap<>();

    static {
        flesh(0xF8EDC8, "apple pear potato turnip parsnip radish banana lychee coconut onion garlic cheese");
        flesh(0xF3DFB2, "bread sandwich burger bun roll bagel croissant toast baguette pita pide pizza pie cookie muffin donut doughnut cake waffle pretzel brioche "
                + "biscuit cracker pogaca acma borek");
        flesh(0xC4705C, "beef steak mutton lamb venison kofte kebab");
        flesh(0xF0CDB4, "pork porkchop ham bacon sausage");
        flesh(0xF4E2C4, "chicken turkey rabbit duck egg");
        flesh(0xF6E6D2, "cod fish tuna trout squid shrimp");
        flesh(0xF09058, "salmon carrot pumpkin orange apricot peach mango papaya persimmon");
        flesh(0xE8503C, "melon watermelon strawberry tomato pomegranate");
        flesh(0xB02848, "beetroot beet cherry plum grape");
        flesh(0xE9D6EC, "chorus fruit dragonfruit");
    }

    public final int size;
    /** 0 is no cell, the rest is opaque. Row 0 lies at the far side. */
    public final int[] color;
    /** Height of the corners, (size + 1) in a row, from 0 to 1. */
    private final double[] high;
    /** A cell is eaten once this share of the meal is over. */
    private final double[] gone;
    private final int flesh;

    private SoftFood(int size, int[] color, int flesh) {
        this.size = size;
        this.color = color;
        this.flesh = flesh;
        this.high = new double[(size + 1) * (size + 1)];
        this.gone = new double[size * size];
    }

    private static void flesh(int color, String words) {
        for (String word : words.split(" ")) {
            FLESH.put(word, color);
        }
    }

    /** The color inside, 0 when nothing is known. */
    static int flesh(String path) {
        String[] parts = path.split("[_/]");
        for (int i = parts.length - 1; i >= 0; i--) {
            String word = parts[i];
            Integer known = FLESH.get(word);
            if (known == null && word.endsWith("ies")) {
                known = FLESH.get(word.substring(0, word.length() - 3) + "y");
            }
            if (known == null && word.endsWith("s")) {
                known = FLESH.get(word.substring(0, word.length() - 1));
            }
            if (known != null) {
                return known;
            }
        }
        return 0;
    }

    /** standing is bitten from above, otherwise from the near right, or from the near left when mirrored. fine takes twice as many cells with rounded steps. */
    public static SoftFood of(int[] picture, String path, boolean standing, boolean mirrored, boolean fine) {
        int[] clean = new int[256];
        for (int i = 0; i < 256; i++) {
            clean[i] = picture[i] >>> 24 < 128 ? 0 : inner(picture, i % 16, i / 16);
        }
        SoftFood food = fine ? new SoftFood(32, twice(clean, 16), flesh(path)) : new SoftFood(16, clean, flesh(path));
        food.swell();
        double step = 16.0 / food.size;
        food.order((x, z) -> {
            double a = mirrored ? 16.0 - (x + 0.5) * step : (x + 0.5) * step;
            double b = (z + 0.5) * step;
            // Teeth leave arcs, a fork a rather straight edge
            return standing ? b + 1.5 * Math.abs(Math.sin(a * 0.62 + 0.4)) + 0.3 * Math.sin(a * 2.3) : 16 - b * 0.55 - a + 0.45 * Math.sin(b * 1.4) + 0.25 * Math.sin(a * 2.2);
        });
        return food;
    }

    public boolean empty() {
        return Arrays.stream(color).allMatch(c -> c == 0);
    }

    /** Whether a cell is still there. */
    public boolean there(int x, int z, double eaten) {
        return x >= 0 && z >= 0 && x < size && z < size && color[z * size + x] != 0 && gone[z * size + x] > eaten + 1e-6;
    }

    /** Pictures have a dark line around them. On a solid body it looks like dirt, so it takes the color next to it. */
    private static int inner(int[] picture, int x, int z) {
        int own = picture[z * 16 + x] | 0xFF000000;
        boolean edge = false;
        for (int b = z - 1; b <= z + 1; b++) {
            for (int a = x - 1; a <= x + 1; a++) {
                edge |= a < 0 || b < 0 || a > 15 || b > 15 || picture[b * 16 + a] >>> 24 < 128;
            }
        }
        if (!edge) {
            return own;
        }
        int best = 0;
        double near = 99.0;
        for (int b = Math.max(0, z - 2); b <= Math.min(15, z + 2); b++) {
            for (int a = Math.max(0, x - 2); a <= Math.min(15, x + 2); a++) {
                int other = picture[b * 16 + a];
                double far = Math.hypot(a - x, b - z) + Math.hypot(a - 7.5, b - 7.5) * 0.3;
                if (other >>> 24 >= 128 && Tone.bright(other) > Tone.bright(own) * 1.35 && far < near) {
                    near = far;
                    best = other;
                }
            }
        }
        return best == 0 ? own : Tone.mix(own, best, 0.7);
    }

    /** Every cell becomes four. One of them takes the color of its two neighbors where those agree, so slanted edges lose their steps. */
    static int[] twice(int[] cells, int size) {
        int[] out = new int[size * size * 4];
        for (int z = 0; z < size; z++) {
            for (int x = 0; x < size; x++) {
                int own = cells[z * size + x];
                int up = z > 0 ? cells[(z - 1) * size + x] : 0;
                int down = z < size - 1 ? cells[(z + 1) * size + x] : 0;
                int left = x > 0 ? cells[z * size + x - 1] : 0;
                int right = x < size - 1 ? cells[z * size + x + 1] : 0;
                int at = z * 2 * size * 2 + x * 2;
                out[at] = same(left, up) && !same(left, down) && !same(up, right) ? up : own;
                out[at + 1] = same(up, right) && !same(up, left) && !same(right, down) ? right : own;
                out[at + size * 2] = same(down, left) && !same(down, right) && !same(left, up) ? left : own;
                out[at + size * 2 + 1] = same(right, down) && !same(right, up) && !same(down, left) ? down : own;
            }
        }
        return out;
    }

    private static boolean same(int one, int two) {
        if (one == 0 || two == 0) {
            return one == two;
        }
        return Math.abs((one >> 16 & 255) - (two >> 16 & 255)) + Math.abs((one >> 8 & 255) - (two >> 8 & 255)) + Math.abs((one & 255) - (two & 255)) < 24;
    }

    /** Thin at the edge and thick in the middle, light spots stand out a little. */
    private void swell() {
        double cell = 16.0 / size;
        double[] far = new double[size * size];
        double light = 0.0;
        int all = 0;
        for (int z = 0; z < size; z++) {
            for (int x = 0; x < size; x++) {
                int i = z * size + x;
                if (color[i] == 0) {
                    continue;
                }
                double edge = 99.0;
                int reach = size / 2;
                for (int b = z - reach; b <= z + reach; b++) {
                    for (int a = x - reach; a <= x + reach; a++) {
                        if (a < 0 || b < 0 || a >= size || b >= size || color[b * size + a] == 0) {
                            edge = Math.min(edge, Math.hypot(a - x, b - z));
                        }
                    }
                }
                far[i] = (edge - 0.5) * cell;
                light += Tone.bright(color[i]);
                all++;
            }
        }
        light /= Math.max(1, all);
        for (int z = 0; z <= size; z++) {
            for (int x = 0; x <= size; x++) {
                double sum = 0.0;
                double spot = 0.0;
                int count = 0;
                for (int k = 0; k < 4; k++) {
                    int a = x - (k & 1);
                    int b = z - (k >> 1);
                    if (a >= 0 && b >= 0 && a < size && b < size && color[b * size + a] != 0) {
                        sum += far[b * size + a];
                        spot += Tone.bright(color[b * size + a]) - light;
                        count++;
                    }
                }
                double depth = count == 0 ? 0.0 : count < 4 ? 0.12 : sum / 4.0;
                double round = Math.sqrt(1.0 - Math.pow(1.0 - Math.min(1.0, depth / 4.6), 2.0));
                high[z * (size + 1) + x] = count == 0 ? 0.0 : Math.max(0.16, round * 0.94 + 0.10 * Math.max(-0.5, Math.min(0.5, spot / count)) * Math.min(1.0, depth));
            }
        }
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

    /** What is left, 16 wide around the middle. thick is the height in units, both lets it swell to both sides. */
    public void left(Mesh.Maker m, double eaten, double thick, boolean both) {
        double cell = 16.0 / size;
        double[] p = new double[high.length * 3];
        for (int i = 0; i < high.length; i++) {
            p[i * 3] = i % (size + 1) * cell - 8.0;
            p[i * 3 + 1] = high[i] * thick;
            p[i * 3 + 2] = i / (size + 1) * cell - 8.0;
        }
        boolean[] there = new boolean[size * size];
        int[] top = new int[size * size];
        int[] inside = new int[size * size];
        for (int i = 0; i < there.length; i++) {
            there[i] = there(i % size, i / size, eaten);
            if (color[i] == 0) {
                continue;
            }
            top[i] = Tone.shade(color[i], 0.98 + 0.05 * Tone.chance(i % size, i / size, 1));
            // At the rim of the picture the skin goes on, only bites show the inside
            boolean rim = false;
            for (int k = 0; k < 4; k++) {
                int a = i % size + (k == 0 ? -1 : k == 1 ? 1 : 0);
                int b = i / size + (k == 2 ? -1 : k == 3 ? 1 : 0);
                rim |= a < 0 || b < 0 || a >= size || b >= size || color[b * size + a] == 0;
            }
            inside[i] = rim ? Tone.shade(color[i], 0.94) : flesh == 0 ? Tone.mix(Tone.shade(color[i], 1.18), 0xFFF4E0, 0.16) : Tone.mix(flesh, color[i], 0.10);
        }
        m.net(Tile.PULP, Tile.CUT, size, size, false, both, 0.0, p, there, top, inside);
    }
}
