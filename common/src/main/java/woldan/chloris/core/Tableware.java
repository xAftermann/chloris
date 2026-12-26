/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The things a Turkish table is laid with: tiled plates and bowls, copper, the slim waisted tea glass, coffee cups and cutlery.
 * In: which glaze, how many sides, what is in it. Out: a Mesh, made once and kept.
 * INVARIANT: everything stands on height 0 around the middle, plates and bowls are 18 wide. client/MealScene places the arms by that.
 * INVARIANT: a glass looks to the south. Its outlines are painted, so whoever draws it turns it to the eye.
 * INVARIANT: sides can be divided by 6, or by 5 for saucers, so the tiles fit around.
 */
package woldan.chloris.core;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public final class Tableware {
    /** Sides near the eye, on a table and on a table far away. */
    public static final int NEAR = 36;
    public static final int TABLE = 18;
    public static final int FAR = 6;
    /** Where food lies on a plate, in a pan and at the bottom of a bowl. */
    public static final double PLATE_FLOOR = 0.5;
    public static final double PAN_FLOOR = 0.5;
    /** How wide the ground of a plate and of a pan is. */
    public static final double PLATE_RADIUS = 5.75;
    public static final double PAN_RADIUS = 7.6;
    public static final double BOWL_FLOOR = 1.75;
    /** Where a full bowl ends. */
    public static final double BOWL_FULL = 6.3;
    /** Where the glass or the cup stands on its saucer. */
    public static final double SAUCER_FLOOR = 0.45;

    private static final double[] BOWL_INSIDE = {9.0, 7.45, 8.75, 7.65, 8.45, 7.45, 8.1, 6.2, 7.5, 4.8, 6.5, 3.4, 5.2, 2.3, 4.0, BOWL_FLOOR};
    /** Radius and height of the tea glass from the brim down. */
    private static final double[] GLASS = {2.72, 9.0, 2.42, 8.2, 2.05, 7.2, 1.84, 6.2, 1.86, 5.4, 2.10, 4.4, 2.42, 3.4, 2.58, 2.5, 2.50, 1.6, 2.22, 0.8, 1.95, 0.35, 1.90, 0.0};
    private static final Map<String, Mesh> MADE = new ConcurrentHashMap<>();

    private Tableware() {
    }

    private static Mesh made(String name, Consumer<Mesh.Maker> plan) {
        Mesh known = MADE.get(name);
        if (known == null) {
            Mesh.Maker maker = new Mesh.Maker();
            plan.accept(maker);
            known = maker.done();
            MADE.put(name, known);
        }
        return known;
    }

    /** The radius of an outline at a height. */
    private static double radius(double[] outline, double y) {
        for (int i = 3; i < outline.length; i += 2) {
            double above = outline[i - 2];
            double below = outline[i];
            if (y <= above && y >= below && above > below) {
                return outline[i - 1] + (outline[i - 3] - outline[i - 1]) * (y - below) / (above - below);
            }
        }
        return y > outline[1] ? outline[0] : outline[outline.length - 2];
    }

    /** How wide the inside of a bowl is at a height. */
    public static double bowlRadius(double y) {
        return radius(BOWL_INSIDE, y);
    }

    /** How high the inside of a bowl lies at a distance from its middle. */
    public static double bowlFloor(double r) {
        for (int i = BOWL_INSIDE.length - 2; i > 0; i -= 2) {
            if (r < BOWL_INSIDE[i - 2]) {
                double part = Math.max(0.0, (r - BOWL_INSIDE[i]) / (BOWL_INSIDE[i - 2] - BOWL_INSIDE[i]));
                return BOWL_INSIDE[i + 1] + (BOWL_INSIDE[i - 1] - BOWL_INSIDE[i + 1]) * part;
            }
        }
        return BOWL_INSIDE[1];
    }

    /** Polished metal: two bright and two dark sides. */
    private static double sheen(double angle) {
        double a = Math.toRadians(angle);
        return 1.0 + 0.14 * Math.sin(2 * a + 0.9) + 0.08 * Math.sin(5 * a + 2.0);
    }

    private static Mesh.Maker.Dye metal(int rgb) {
        return (angle, y) -> Tone.shade(rgb, sheen(angle));
    }

    // ---------------------------------------------------------------- tiles

    public static Mesh plate(boolean blue, int sides) {
        return made("plate " + blue + sides, m -> {
            m.tint(0xF6F6F6).disc(blue ? Tile.WELLBLUE : Tile.WELL, sides, 5.75, PLATE_FLOOR, true);
            m.tint(0xFFFFFF).hollow(blue ? Tile.RIMBLUE : Tile.RIM, sides, 6, new double[] {1, 1, 0.98, 0.86}, 9.0, 1.45, 8.75, 1.65, 6.3, 1.15, 5.75, PLATE_FLOOR);
            m.tint(0xE8E8E8).wall(Tile.GLAZE, sides, 12, null, 9.0, 1.45, 8.8, 1.15, 6.4, 0.45, 4.6, 0.3, 4.6, 0.0, 4.0, 0.0, 4.0, 0.25, 0.0, 0.25);
        });
    }

    public static Mesh bowl(boolean blue, int sides) {
        return made("bowl " + blue + sides, m -> {
            m.wall(blue ? Tile.BOWLBLUE : Tile.BOWL, sides, 6, new double[] {1, 1, 1, 0.98, 0.94, 0.86, 0.78},
                    9.0, 7.45, 8.78, 6.6, 8.3, 5.2, 7.5, 3.7, 6.3, 2.3, 4.9, 1.3, 4.2, 1.0);
            m.tint(0xDDDDDD).wall(Tile.GLAZE, sides, 6, null, 4.2, 1.0, 4.3, 0.0, 3.6, 0.0, 3.4, 0.7, 0.0, 0.7);
            m.tint(0xFFFFFF).hollow(Tile.INNER, sides, 6, new double[] {1, 1, 0.97, 0.90, 0.84, 0.80, 0.78, 0.78}, BOWL_INSIDE);
            m.tint(0xC8C8C8).disc(Tile.GROUND, sides, 4.0, BOWL_FLOOR, true);
        });
    }

    public static Mesh saucer(int sides) {
        return made("saucer " + sides, m -> {
            m.tint(0xF4F4F4).disc(Tile.SAUCER, sides, 3.5, SAUCER_FLOOR, true);
            m.tint(0xFFFFFF).hollow(Tile.BRIM, sides, 5, new double[] {1, 1, 0.98, 0.88}, 6.0, 1.15, 5.8, 1.3, 4.0, 0.85, 3.5, SAUCER_FLOOR);
            m.tint(0xE8E8E8).wall(Tile.GLAZE, sides, 10, null, 6.0, 1.15, 5.85, 0.95, 4.2, 0.35, 3.1, 0.25, 3.1, 0.0, 0.0, 0.0);
        });
    }

    // ---------------------------------------------------------------- copper

    /** A shallow pan with two handles, for eggs and all that comes sizzling to the table. */
    public static Mesh pan(int sides) {
        return made("pan " + sides, m -> {
            m.dye(metal(0xFFFFFF)).wall(Tile.COPPER, sides, 6, null, 8.7, 2.9, 8.5, 2.6, 8.0, 0.5, 7.4, 0.0);
            m.tint(0xB0B0B0).wall(Tile.COPPER, sides, 6, null, 7.4, 0.0, 0.0, 0.0);
            m.dye((angle, y) -> Tone.shade(0xDCDFE4, sheen(angle + 90) * (0.72 + 0.10 * y))).hollow(Tile.WHITE, sides, sides, null, 8.4, 2.9, 8.2, 2.6, PAN_RADIUS, PAN_FLOOR);
            m.tint(0xE8E8E8).disc(Tile.TIN, sides, PAN_RADIUS, PAN_FLOOR, true);
            m.dye(metal(0xF6C08C)).hollow(Tile.WHITE, sides, sides, null, 8.7, 2.9, 8.4, 2.9);
            for (int side = -1; side <= 1; side += 2) {
                m.keep().scale(side, 1, 1).tint(0xF2B070);
                m.tube(Tile.GOLD, 6, 1, false, new double[] {8.3, 2.1, -1.9, 0.34}, new double[] {9.5, 2.5, -1.8, 0.36}, new double[] {10.3, 2.8, -1.0, 0.36},
                        new double[] {10.5, 2.9, 0.0, 0.36}, new double[] {10.3, 2.8, 1.0, 0.36}, new double[] {9.5, 2.5, 1.8, 0.36}, new double[] {8.3, 2.1, 1.9, 0.34});
                m.back();
            }
        });
    }

    /** A beaten cup for cold drinks with an engraved band. */
    public static Mesh mug(int sides) {
        return made("mug " + sides, m -> {
            m.dye(metal(0xFFFFFF)).wall(Tile.COPPER, sides, 2, null, 3.45, 8.2, 3.30, 7.4, 3.10, 6.4);
            m.wall(Tile.ENGRAVED, sides, 2, null, 3.18, 6.4, 3.02, 4.6);
            m.wall(Tile.COPPER, sides, 2, null, 2.94, 4.6, 2.60, 2.0, 2.35, 0.4, 2.35, 0.0);
            m.tint(0xF0A468).hollow(Tile.WHITE, sides, sides, null, 3.18, 6.4, 3.08, 6.4).tint(0x8A4A28).wall(Tile.WHITE, sides, sides, null, 3.02, 4.6, 2.90, 4.6);
            m.tint(0x909090).wall(Tile.COPPER, sides, 1, null, 2.35, 0.0, 0.0, 0.0);
            m.dye(metal(0xF8C896)).hollow(Tile.WHITE, sides, sides, null, 3.45, 8.2, 3.15, 8.2);
            m.dye((angle, y) -> Tone.shade(0xDCDFE4, sheen(angle + 90) * (0.55 + 0.05 * y))).hollow(Tile.WHITE, sides, sides, null, 3.15, 8.2, 2.7, 4.5, 2.1, 0.5);
            m.tint(0x9A9A9A).disc(Tile.TIN, sides, 2.1, 0.5, true);
        });
    }

    /** What is in the copper cup, left from 1 to 0. */
    public static Mesh cold(int drink, double left, int sides) {
        return made("cold " + drink + " " + step(left) + " " + sides, m -> {
            double y = 0.7 + 6.6 * step(left);
            double r = 2.12 + (3.08 - 2.12) * (y - 0.5) / 7.7;
            m.tint(drink).disc(Tile.FOAM, sides, r, y, true);
            if (left > 0.3) {
                // Froth stands in small heaps
                for (int i = 0; i < 5; i++) {
                    double angle = i * 2.4;
                    m.keep().move(Math.sin(angle) * r * 0.55, y, Math.cos(angle) * r * 0.55).tint(0xFFFFFF);
                    m.hollow(Tile.FOAM, 6, 1, null, 0.62, 0.0, 0.45, 0.28, 0.0, 0.36).back();
                }
            }
        });
    }

    private static double step(double left) {
        return Math.round(Math.max(0.0, Math.min(1.0, left)) * 24.0) / 24.0;
    }

    // ---------------------------------------------------------------- tea and coffee

    /** The slim waisted glass without what is in it. clear is for games that can see through it, the other one is drawn by its outlines alone. */
    public static Mesh glass(boolean clear, int sides) {
        return made("glass " + clear + sides, m -> {
            Tile tile = clear ? Tile.CLEAR : Tile.LINES;
            m.keep().turn('y', 180).wall(tile, sides, 1, null, GLASS);
            double[] inside = GLASS.clone();
            for (int i = 0; i < inside.length; i += 2) {
                inside[i] -= 0.12;
            }
            m.hollow(tile, sides, 1, null, inside).back();
        });
    }

    /** The gold line around the brim. */
    public static Mesh brim(int sides) {
        return made("brim " + sides, m -> m.wall(Tile.GOLD, sides, 1, null, 2.70, 9.10, 2.78, 9.04, 2.74, 8.72).hollow(Tile.GOLD, sides, 1, null, 2.70, 9.10, 2.56, 9.04, 2.52, 8.72));
    }

    /** Tea in the glass, darker below and at the sides, with the light gathered in its middle. */
    public static Mesh tea(int main, int light, double left, int sides) {
        double share = step(left);
        return share <= 0.0 ? Mesh.NOTHING : made("tea " + main + " " + light + " " + share + " " + sides, m -> {
            double high = 0.6 + 7.5 * share;
            double[] outline = new double[GLASS.length + 2];
            int n = 0;
            outline[n++] = radius(GLASS, high) - 0.24;
            outline[n++] = high;
            for (int i = 0; i < GLASS.length; i += 2) {
                if (GLASS[i + 1] < high - 0.05 && GLASS[i + 1] > 0.6) {
                    outline[n++] = GLASS[i] - 0.24;
                    outline[n++] = GLASS[i + 1];
                }
            }
            outline[n++] = radius(GLASS, 0.6) - 0.30;
            outline[n++] = 0.55;
            int deep = Tone.shade(main, 0.80);
            m.dye((angle, y) -> {
                double front = Math.max(0.0, -Math.cos(Math.toRadians(angle)));
                double glow = 0.75 * Math.pow(front, 3.0) * (0.55 + 0.45 * y / 8.1);
                return Tone.mix(deep, light, glow);
            });
            m.keep().turn('y', 180).wall(Tile.TEA, sides, 1, null, java.util.Arrays.copyOf(outline, n)).back();
            m.tint(Tone.mix(main, light, 0.45)).disc(Tile.TEATOP, sides, outline[0], high, true);
        });
    }

    /** A small cup of tiled porcelain. handle is 1 for a handle to the right and -1 for one to the left. */
    public static Mesh cup(int handle, int sides) {
        return made("cup " + handle + " " + sides, m -> {
            m.wall(Tile.CUP, sides, 3, new double[] {1, 1, 1, 0.94, 0.84}, 3.15, 5.6, 3.05, 4.2, 2.95, 3.0, 2.60, 1.5, 1.90, 0.6);
            m.tint(0xE4E4E4).wall(Tile.GLAZE, sides, 3, null, 1.90, 0.6, 1.75, 0.45, 1.85, 0.0, 0.0, 0.0);
            m.tint(0xFFFFFF).hollow(Tile.GLAZE, sides, 3, new double[] {1, 0.98, 0.88, 0.76}, 3.15, 5.6, 2.90, 5.55, 2.65, 2.8, 1.7, 0.9);
            m.tint(0xC0C0C0).disc(Tile.GLAZE, sides, 1.7, 0.9, true).tint(0xFFFFFF);
            double[][] loop = new double[7][];
            for (int i = 0; i < loop.length; i++) {
                double angle = Math.toRadians(110.0 - 36.0 * i);
                loop[i] = new double[] {handle * (2.95 + 1.35 * Math.cos(angle) + 0.25), 3.1 + 1.25 * Math.sin(angle), 0.0, 0.33};
            }
            m.tube(Tile.GLAZE, 6, 1, false, loop);
        });
    }

    public static Mesh coffee(int main, double left, int sides) {
        double share = step(left);
        return share <= 0.0 ? Mesh.NOTHING : made("coffee " + main + " " + share + " " + sides, m -> {
            double y = 1.1 + 3.6 * share;
            // The foam is brown already, other drinks shine through
            m.tint(main == 0x4A2A18 ? 0xFFFFFF : Tone.mix(main, 0xFFFFFF, 0.35)).disc(main == 0x4A2A18 ? Tile.COFFEE : Tile.TEATOP, sides, 1.75 + 0.97 * (y - 0.9) / 3.0, y, true);
        });
    }

    /** What lies beside the drink: two cubes of sugar for tea, a piece of lokum for coffee. right is the side of the hand that drinks. */
    public static Mesh sweet(Serving serving, boolean right) {
        return made("sweet " + serving + right, m -> {
            m.scale(1.0).move(right ? -3.5 : 3.5, 1.02, -2.7).turn('y', right ? 50 : -50);
            if (serving == Serving.CUP) {
                m.turn('x', -6).tint(0xF3B9C6).box(Tile.PULP, -0.75, 0.0, -0.6, 0.75, 1.05, 0.6);
                m.tint(0xFFFFFF).box(Tile.SUGAR, -0.70, 1.05, -0.55, 0.70, 1.14, 0.55);
                m.tint(0x86B048).keep().move(0.15, 1.1, 0.1).box(Tile.NUTS, -0.22, 0.0, -0.18, 0.22, 0.14, 0.18).back();
            } else {
                m.box(Tile.SUGAR, -0.95, 0.0, -0.55, 0.05, 0.95, 0.45).move(0.75, 0.0, 0.15).turn('y', 24).box(Tile.SUGAR, -0.5, 0.0, -0.5, 0.5, 0.95, 0.5);
            }
        });
    }

    // ---------------------------------------------------------------- cutlery and bread, the tip in the north and the handle along z

    private static void handle(Mesh.Maker m) {
        m.beam(Tile.STEEL, new double[] {0, -0.10, 4.6, 0.80, 0.26}, new double[] {0, 0.02, 5.5, 0.40, 0.28}, new double[] {0, 0.30, 8.0, 0.36, 0.26},
                new double[] {0, 0.32, 10.5, 0.46, 0.26}, new double[] {0, 0.18, 12.8, 0.78, 0.28}, new double[] {0, 0.08, 14.2, 0.88, 0.30}, new double[] {0, 0.04, 15.0, 0.46, 0.26});
    }

    public static Mesh fork() {
        return made("fork", m -> {
            for (double x = -1.5; x < 2.0; x += 1.0) {
                m.beam(Tile.STEEL, new double[] {x * 0.97, 0.34, -1.0, 0.13, 0.10}, new double[] {x, 0.06, 0.6, 0.23, 0.16}, new double[] {x, -0.16, 2.7, 0.27, 0.21});
            }
            m.beam(Tile.STEEL, new double[] {0, -0.16, 2.6, 1.77, 0.21}, new double[] {0, -0.20, 3.7, 1.66, 0.25}, new double[] {0, -0.10, 4.6, 0.80, 0.26});
            handle(m);
        });
    }

    public static Mesh spoon() {
        return made("spoon", m -> {
            m.keep().move(0, 0, 1.6).scale(0.90, 1.0, 1.36);
            // Light gathers at the far end of the hollow
            m.dye((angle, y) -> Tone.shade(0xD3D8DF, 0.86 - 0.20 * Math.cos(Math.toRadians(angle)) - 0.16 * y)).hollow(Tile.WHITE, 16, 16, null,
                    2.06, 0.26, 1.90, 0.18, 1.45, -0.32, 0.80, -0.60, 0.0, -0.68);
            m.dye((angle, y) -> Tone.shade(0xD3D8DF, 0.96 + 0.16 * y)).wall(Tile.WHITE, 16, 16, null, 2.06, 0.26, 2.0, 0.05, 1.50, -0.56, 0.75, -0.84, 0.0, -0.90);
            m.tint(0xFFFFFF).back();
            handle(m);
        });
    }

    /** Two slices of white bread, one leans on the other. */
    public static Mesh bread() {
        return made("bread", m -> {
            for (int i = 0; i < 2; i++) {
                m.keep();
                if (i == 1) {
                    m.move(0.7, 1.05, -0.5).turn('y', 24).turn('x', 7).scale(0.94);
                }
                slice(m, 1.05);
                m.back();
            }
        });
    }

    /** One slice to eat with, its round end is the tip. */
    public static Mesh slice() {
        return made("slice", m -> slice(m.scale(0.9, 1.0, 1.0), 0.95));
    }

    /** One slice, flat on the ground. */
    private static void slice(Mesh.Maker m, double thick) {
        m.tint(0xFFFFFF).slab(Tile.CRUMB, Tile.CRUST, 0.0, thick, -2.4, 1.6, 2.4, 1.6, 2.75, 0.8, 2.7, -0.3, 2.2, -1.2, 1.2, -1.75, 0.0, -1.95, -1.2, -1.75, -2.2, -1.2, -2.7, -0.3, -2.75, 0.8);
    }
}
