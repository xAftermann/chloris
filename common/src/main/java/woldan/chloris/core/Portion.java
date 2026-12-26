/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * One food in all the ways it is seen: on its plate, in its bowl, in the hand and on the fork.
 * In: its name, its serving, its picture and its colors. Out: a Mesh for every state, made when it is needed for the first time.
 * INVARIANT: knows nothing of the game, client/MealTable gives it the picture and the colors.
 * INVARIANT: only the drawings used last are kept, a player may carry hundreds of foods.
 */
package woldan.chloris.core;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

public final class Portion {
    private static final int KEPT = 96;
    private static final Map<String, Mesh> MADE = new LinkedHashMap<>(64, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Mesh> eldest) {
            return size() > KEPT;
        }
    };

    private final String key;
    private final String path;
    /** Null for foods of other mods and of the game. */
    private final Dish dish;
    /** Null for bottles and all that stands as it is. */
    public final Serving serving;
    private final int[] picture;
    private final int[] colors;

    /** picture may be null, colors never. key must differ for everything that looks different. */
    public Portion(String key, String path, Dish dish, Serving serving, int[] picture, int[] colors) {
        this.key = key;
        this.path = path;
        this.dish = dish;
        this.serving = serving;
        this.picture = picture;
        this.colors = colors;
    }

    /** Forgets all drawings, for new resource packs. */
    public static void forget() {
        synchronized (MADE) {
            MADE.clear();
        }
    }

    private Mesh made(String state, Consumer<Mesh.Maker> plan) {
        synchronized (MADE) {
            Mesh known = MADE.get(key + state);
            if (known == null) {
                Mesh.Maker maker = new Mesh.Maker();
                plan.accept(maker);
                known = maker.done();
                MADE.put(key + state, known);
            }
            return known;
        }
    }

    /** The color of a drink or the first one of a food. */
    public int color() {
        return colors[0];
    }

    /** The light in a drink. */
    public int light() {
        return colors[colors.length - 1];
    }

    /** Whether there is anything to draw. */
    public boolean known() {
        return picture != null || serving != null && (serving.drink() || serving.deep() || serving == Serving.PAN) || dish != null && served(0.0, false, false).faces() > 0;
    }

    /** Light food lies on cobalt and dark food on white. */
    public boolean blue() {
        double light = Tone.bright(colors[0]);
        return light > 0.62 || light > 0.40 && (path.hashCode() & 1) == 0;
    }

    /** On a plate, in a bowl or in a pan, in the units of Tableware. mirrored is for those who eat with the left hand. */
    public Mesh served(double eaten, boolean near, boolean mirrored) {
        return made(" served " + Math.round(eaten * 60) + near + mirrored, m -> {
            Mesh.Maker own = new Mesh.Maker();
            if (dish != null && Dishes.served(own, dish, eaten, near)) {
                // Turned by a quarter, the bites start at the near left
                m.turn('y', mirrored ? -90 : 0).add(own.done());
            } else if (serving != null && (serving.deep() || serving == Serving.PAN)) {
                Dishes.bowl(m.turn('y', mirrored ? -90 : 0), path, serving, colors, eaten, near);
            } else if (picture != null) {
                m.move(0, Tableware.PLATE_FLOOR + 0.02, 0).scale(serving == Serving.HAND ? 0.70 : 0.76, 1.0, serving == Serving.HAND ? 0.70 : 0.76);
                SoftFood.of(picture, path, false, mirrored, near).left(m, eaten, serving == Serving.HAND ? 2.2 : 2.8, false);
            }
        });
    }

    /** All of it seen from far away, some faces only. A street of taverns has hundreds of plates. */
    public Mesh far(double eaten, boolean bare) {
        return made(" far " + Math.round(eaten * 6) + bare, m -> {
            int sides = Tableware.FAR;
            double left = 1.0 - Math.round(eaten * 6) / 6.0;
            if (serving != null && serving.drink()) {
                int side = serving == Serving.GLASS ? Tone.shade(colors[0], 0.9) : serving == Serving.COPPER ? 0xC67A4A : 0xF4F1E8;
                m.tint(0xF4F1E8).disc(Tile.WHITE, sides, 5.6, 0.5, true);
                m.tint(side).wall(Tile.WHITE, sides, 1, null, 2.7, 8.4, 2.0, 5.0, 2.6, 0.5).tint(colors[0]).disc(Tile.WHITE, sides, 2.7, 8.4, true);
                return;
            }
            boolean deep = serving != null && (serving.deep() || serving == Serving.PAN);
            if (!bare) {
                int ware = serving == Serving.PAN ? 0xC67A4A : blue() ? 0x3A5CAE : 0xDDE2EA;
                m.tint(ware).wall(Tile.WHITE, sides, 1, null, 8.6, deep ? 6.0 : 1.3, 4.6, 0.0).disc(Tile.WHITE, sides, 8.6, deep ? 6.0 : 1.3, true);
            }
            if (left > 0.05) {
                double wide = deep ? 7.4 : 5.2 * Math.sqrt(left);
                double y = bare ? 0.0 : deep ? 6.05 : 1.35;
                m.tint(colors[0]).wall(Tile.WHITE, sides, 1, null, 0.0, y + (deep ? 0.6 : 2.4), wide * 0.7, y + (deep ? 0.5 : 1.9), wide, y);
            }
            m.tint(0xFFFFFF);
        });
    }

    /** In the bare hand or standing for itself, lying on its back around the middle. */
    public Mesh held(double eaten, boolean near) {
        return made(" held " + Math.round(eaten * 60) + near, m -> {
            if ((dish == null || !Dishes.held(m, dish, eaten)) && picture != null) {
                SoftFood.of(picture, path, true, false, near).left(m, eaten, 2.25, true);
            }
        });
    }

    /** What the fork, the spoon or the bread carries. */
    public Mesh bite(int number) {
        return made(" bite " + number, m -> {
            if (dish == null || !Dishes.bite(m, dish, number)) {
                Dishes.bite(m, path, serving == null ? Serving.FORK : serving, colors, number);
            }
        });
    }

    /** Where the next bite is taken, x, y and z in units. */
    public double[] touch(int bite, int all, boolean mirrored) {
        double[] at = Dishes.touch(dish, bite, all);
        double eaten = (double) bite / all;
        double y = serving == Serving.PAN ? 1.8 : serving != null && serving.deep() ? Tableware.BOWL_FULL - 0.3 - 3.9 * eaten : 2.0;
        // The same quarter turn as in served()
        boolean turned = mirrored && (dish != null || serving != null && serving.deep());
        return turned ? new double[] {-at[1], y, at[0]} : new double[] {mirrored ? -at[0] : at[0], y, at[1]};
    }
}
