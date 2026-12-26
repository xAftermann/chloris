/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The own shapes of the dishes of Chloris: baklava in diamonds, künefe with its cheese, a twisted simit, stuffed peppers and the rest.
 * In: a dish and how much of it is eaten. Out: calls to a Mesh.Maker that stand on the ground of core/Tableware.
 * INVARIANT: served() draws nothing once all of it is eaten. Bites start at the near right side.
 * INVARIANT: a dish without a shape of its own answers false, core/SoftFood then blows up its picture.
 */
package woldan.chloris.core;

public final class Dishes {
    private static final int GREEN = 0x5C9A38;
    private static final int BERRY = 0x3E4CB8;

    private interface Hill {
        double at(double x, double z);
    }

    private interface Paint {
        int at(double x, double z);
    }

    private interface Spot {
        void at(int number, double x, double z);
    }

    private Dishes() {
    }

    // ---------------------------------------------------------------- what is where

    /** On a plate, in a bowl or in a pan. False when the dish has no shape of its own. */
    public static boolean served(Mesh.Maker m, Dish dish, double eaten, boolean near) {
        double e = Math.max(0.0, Math.min(1.0, eaten));
        boolean left = e < 0.999;
        switch (dish) {
            case LENTIL_SOUP -> soup(m, e, 0xEBA03A, Tile.SWIRL, near);
            case SUN_TOMATO_SOUP -> tomatoSoup(m, e, near);
            case LOTUS_TRUFFLE_SOUP -> lotusSoup(m, e, near);
            case WILD_HERB_STEW -> stew(m, e, near);
            case VANILLA_CUSTARD -> custard(m, e, near);
            case MANTI -> manti(m, e, near);
            case BULGUR_PILAF -> pilaf(m, e, near);
            case BOTANICAL_GARDEN_SALAD -> salad(m, e, near);
            case DRAGONFRUIT_SORBET -> sorbet(m, e, near);
            case MENEMEN -> menemen(m, e, near);
            case STUFFED_PEPPERS -> pieces(3, e, (i, x, z) -> pepper(m, x * 2.75, z * 2.75, i, near));
            case BAKLAVA -> pieces(4, e, (i, x, z) -> {
                m.keep().move(x * 2.8, Tableware.PLATE_FLOOR, z * 2.8).turn('y', Math.toDegrees(Math.atan2(x, z)));
                baklava(m);
                m.back();
            });
            case HONEY_GLAZED_FIGS, STUFFED_FIG_PLATTER -> pieces(4, e, (i, x, z) -> {
                m.keep().move(x * 2.9, Tableware.PLATE_FLOOR, z * 2.9).turn('y', Math.toDegrees(Math.atan2(x, z)) + 25);
                fig(m, dish == Dish.STUFFED_FIG_PLATTER, near);
                m.back();
            });
            default -> {
                if (left) {
                    return whole(m, dish, e, near);
                }
                return shaped(dish);
            }
        }
        return true;
    }

    private static boolean shaped(Dish dish) {
        return switch (dish) {
            case KUNEFE, LAHMACUN, SIMIT, STRAWBERRY_CREAM_TART, STARFRUIT_TARTLET, BLUEBERRY_PANCAKE_STACK, BLACKBERRY_CRUMBLE, HONEYED_FIG_CAKE, NECTAR_GLAZED_ROAST -> true;
            default -> false;
        };
    }

    /** Everything that is one piece and gets smaller by slices. */
    private static boolean whole(Mesh.Maker m, Dish dish, double e, boolean near) {
        switch (dish) {
            case KUNEFE -> kunefe(m, e, near);
            case LAHMACUN -> lahmacun(m, e, near);
            case SIMIT -> {
                m.keep().move(0, 1.75, 0).turn('x', 90).scale(0.86);
                simit(m, 45, e, near);
                m.back();
            }
            case STRAWBERRY_CREAM_TART -> tart(m, e, false, near);
            case STARFRUIT_TARTLET -> tart(m, e, true, near);
            case BLUEBERRY_PANCAKE_STACK -> pancakes(m, e, near);
            case BLACKBERRY_CRUMBLE -> crumble(m, e, near);
            case HONEYED_FIG_CAKE -> cake(m, e);
            case NECTAR_GLAZED_ROAST -> roast(m, e, near);
            default -> {
                return false;
            }
        }
        return true;
    }

    /** In the bare hand, lying on its back with the end that is bitten first in the north. */
    public static boolean held(Mesh.Maker m, Dish dish, double eaten) {
        if (dish != Dish.LAHMACUN && dish != Dish.SIMIT) {
            return false;
        }
        if (eaten < 0.999) {
            m.keep().turn('x', -90);
            if (dish == Dish.LAHMACUN) {
                m.scale(1.2);
                roll(m, eaten);
            } else {
                simit(m, 180, eaten, true);
            }
            m.back();
        }
        return true;
    }

    /** What a fork, a spoon or a piece of bread carries, around the origin and about three wide. False for dishes without a shape. */
    public static boolean bite(Mesh.Maker m, Dish dish, int number) {
        switch (dish) {
            case BAKLAVA -> {
                m.keep().move(0, -0.6, 0).turn('y', 40).scale(0.62);
                baklava(m);
                m.back();
            }
            case KUNEFE -> {
                m.slab(Tile.THREADS, Tile.MELT, -0.6, 0.8, -1.2, -1.1, -1.4, 1.0, 1.1, 1.2, 1.3, -0.8);
                for (int i = 0; i < 3; i++) {
                    m.tint(0xFFF6E0).tube(Tile.WHITE, 4, 1, false, new double[] {-0.7 + 0.7 * i, -0.4, 0.2 * i, 0.10}, new double[] {-0.6 + 0.6 * i, -1.6 - 0.4 * i, 0.1, 0.07},
                            new double[] {-0.5 + 0.6 * i, -2.5 - 0.7 * i, 0.2, 0.03}).tint(0xFFFFFF);
                }
            }
            case STUFFED_PEPPERS -> {
                m.tint(number % 3 == 1 ? 0xD03A22 : GREEN).round(Tile.SKIN, false, 12, 3, 120, 300, null, 1.2, 1.0, 1.5, 0.2, 1.2, -0.7);
                m.tint(0xF0DDB4).keep().scale(1.0, 0.8, 1.0).ball(Tile.GRAINS, 8, 4, 1.25).back().tint(0xFFFFFF);
            }
            case MANTI -> {
                m.tint(0xFFFFFF).keep().move(0, -0.45, 0).scale(1.1, 0.35, 1.2).ball(Tile.YOGHURT, 10, 4, 1.35).back();
                dumpling(m.keep().move(-0.2, 0.0, 0.1), number, true);
                m.back();
            }
            case MENEMEN -> m.keep().scale(1.25, 0.55, 1.1).ball(Tile.EGGS, 9, 5, 1.35).back();
            case BULGUR_PILAF -> {
                m.tint(0xE2B258).keep().scale(1.15, 0.6, 1.25).ball(Tile.GRAINS, 10, 5, 1.3).back();
                m.tint(0xF2DCA0).keep().move(0.4, 0.55, -0.2).ball(Tile.PULP, 6, 4, 0.5).back().tint(0xFFFFFF);
            }
            case STRAWBERRY_CREAM_TART, STARFRUIT_TARTLET -> {
                m.tint(0xE2AA62).slab(Tile.DOUGH, Tile.CRUST, -0.7, -0.1, -1.0, -1.2, -1.4, 1.1, 1.2, 1.1, 1.0, -1.1);
                m.tint(dish == Dish.STARFRUIT_TARTLET ? 0xFBE28A : 0xFFFFFF).slab(Tile.YOGHURT, Tile.YOGHURT, -0.1, 0.5, -0.9, -1.0, -1.2, 0.9, 1.0, 0.9, 0.9, -0.9).tint(0xFFFFFF);
                if (dish == Dish.STRAWBERRY_CREAM_TART) {
                    strawberry(m.keep().move(0, 0.5, 0).scale(0.9), number);
                    m.back();
                }
            }
            case BLUEBERRY_PANCAKE_STACK -> {
                for (int i = 0; i < 2; i++) {
                    m.tint(0xD8964C).slab(Tile.DOUGH, Tile.CRUMB, -0.7 + 0.65 * i, -0.05 + 0.65 * i, -1.2, -1.0, -1.3, 1.1, 1.2, 1.1, 1.1, -1.1);
                }
                m.tint(BERRY).keep().move(0.2, 0.95, 0).ball(Tile.PULP, 7, 4, 0.55).back().tint(0xFFFFFF);
            }
            case BOTANICAL_GARDEN_SALAD -> {
                for (int i = 0; i < 4; i++) {
                    leaf(m, -0.5 + 0.35 * i, 0.1 + 0.18 * i, 0.3 - 0.2 * i, i * 100 + number * 30, 2.4, 15);
                }
                m.tint(0xE84A2C).keep().move(0.3, 0.5, 0.2).ball(Tile.PULP, 7, 4, 0.62).back().tint(0xFFFFFF);
            }
            case HONEY_GLAZED_FIGS, STUFFED_FIG_PLATTER -> {
                m.keep().move(0, -0.7, 0).scale(0.62);
                fig(m, dish == Dish.STUFFED_FIG_PLATTER, false);
                m.back();
            }
            case DRAGONFRUIT_SORBET -> m.tint(number % 2 == 0 ? 0xF060A8 : 0xFFF0F6).keep().scale(1.15, 0.7, 1.25).ball(Tile.PULP, 10, 5, 1.3).back().tint(0xFFFFFF);
            case NECTAR_GLAZED_ROAST -> m.tint(0xB86038).slab(Tile.FIBRE, Tile.FIBRE, -0.6, 0.7, -1.1, -1.2, -1.4, 0.9, 0.9, 1.3, 1.3, -0.7).tint(0xFFFFFF);
            default -> {
                return false;
            }
        }
        return true;
    }

    /** Where a bite is taken, x and z in units. Pieces and slices go around, everything else is eaten from the near right to the far left. */
    static double[] touch(Dish dish, int bite, int all) {
        int count = dish == Dish.STUFFED_PEPPERS || dish == Dish.DRAGONFRUIT_SORBET ? 3
                : dish == Dish.BAKLAVA || dish == Dish.HONEY_GLAZED_FIGS || dish == Dish.STUFFED_FIG_PLATTER ? 4 : 0;
        if (count > 0) {
            int gone = count - (int) Math.round(count * (1.0 - (bite + 1.0) / all));
            double angle = Math.toRadians(45.0 + 360.0 * Math.max(0, gone - 1) / count);
            return new double[] {Math.sin(angle) * 2.6, Math.cos(angle) * 2.6};
        }
        if (dish == Dish.HONEYED_FIG_CAKE) {
            return new double[] {0.3, 3.6 - 7.0 * bite / all};
        }
        if (dish == Dish.NECTAR_GLAZED_ROAST) {
            return new double[] {3.4 - 6.4 * bite / all, 1.8 - 3.2 * bite / all};
        }
        if (dish != null && dish != Dish.BLACKBERRY_CRUMBLE && shaped(dish)) {
            double angle = Math.toRadians(-15.0 + 360.0 * (bite + 0.5) / all);
            return new double[] {Math.sin(angle) * 3.0, Math.cos(angle) * 3.0};
        }
        double walk = all < 2 ? 0.0 : (double) bite / (all - 1);
        return new double[] {3.4 - 5.8 * walk, 2.9 - 4.8 * walk};
    }

    /** What lies in a bowl or a pan of any other mod, made of the colors of the food. The name says how it looks. */
    static void bowl(Mesh.Maker m, String path, Serving serving, int[] colors, double eaten, boolean near) {
        double e = Math.max(0.0, Math.min(1.0, eaten));
        if (e >= 0.999) {
            return;
        }
        int main = colors[0];
        int salt = path.hashCode();
        if (serving == Serving.PAN) {
            menemen(m, e, near);
        } else if (serving == Serving.BREAD) {
            // Smooth, with a turn drawn into it and oil in the middle
            mound(m, Tile.YOGHURT, 7.9, e, near, Dishes::bowlGround, (x, z) -> {
                double r = Math.hypot(x, z);
                return 5.5 + 0.35 * Math.sin(r * 2.6 - Math.atan2(x, z)) * Math.min(1.0, r / 1.5) - 0.7 * Math.exp(-r * r / 2.2);
            }, (x, z) -> Math.hypot(x, z) < 1.9 && e < 0.5 ? Tone.mix(main, 0xC8901C, 0.55) : main);
            if (e < 0.5) {
                leaf(m, -0.5, 6.1, -1.6, 40, 2.1, 8);
            }
        } else if (says(path, "salad salata piyaz slaw greens")) {
            salad(m, e, near);
        } else if (says(path, "rice pilaf pilav bulgur risotto couscous kisir kuskus beans fasulye nohut cereal quinoa")) {
            loose(m, Tile.GRAINS, colors, e, salt, near);
        } else if (serving == Serving.FORK_BOWL) {
            loose(m, Tile.NOODLES, colors, e, salt, near);
        } else if (says(path, "custard pudding muhallebi sutlac kazandibi asure yogurt yoghurt mousse jelly cream dondurma sorbet porridge oatmeal")) {
            mound(m, Tile.YOGHURT, 8.1, e, near, Dishes::bowlGround, (x, z) -> 6.1 + 0.5 * Math.sqrt(Math.max(0.0, 1.0 - (x * x + z * z) / 66.0)), (x, z) -> main);
            chunks(m, colors, e, near, 7, 6.6, salt);
        } else {
            double y = level(e);
            liquid(m, y, main, near);
            chunks(m, colors, 0.45 * e, near, 13, y, salt);
            leaf(m, 0.4, y + 0.24, -0.6, salt % 360, 2.2, 7);
        }
    }

    private static boolean says(String path, String words) {
        for (String part : path.split("[_/]")) {
            for (String word : words.split(" ")) {
                if (part.equals(word) || word.length() > 3 && part.endsWith(word)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void loose(Mesh.Maker m, Tile tile, int[] colors, double e, int salt, boolean near) {
        Hill top = (x, z) -> 5.9 + 2.2 * Math.sqrt(Math.max(0.0, 1.0 - (x * x + z * z) / 66.0)) + bumps(x, z, 0.12);
        mound(m, tile, 8.1, e, near, Dishes::bowlGround, top, (x, z) -> colors[0]);
        spread(near ? 16 : 7, 6.8, (i, x, z) -> {
            if (left(x, z, 8.1, e) > 0.6) {
                cube(m, Tile.PULP, x, top.at(x, z) + 0.12, z, i * 53 + salt % 90, 0.9 + 0.4 * Tone.chance(i, salt, 2), colors[(i + 1) % colors.length]);
            }
        });
    }

    /** Small pieces that swim. */
    private static void chunks(Mesh.Maker m, int[] colors, double e, boolean near, int count, double y, int salt) {
        double r = Tableware.bowlRadius(Math.min(y, Tableware.BOWL_FULL)) * 0.84;
        int wide = colors.length < 2 ? 0 : (int) Math.round((near ? count : count / 2.0) * (1.0 - e));
        spread(wide, r, (i, x, z) -> {
            int color = colors[1 + (int) (Tone.chance(i, salt, 3) * 0.999 * (colors.length - 1))];
            if (i % 3 == 0) {
                m.tint(color).keep().move(x, y + 0.08, z).turn('y', i * 40).turn('x', 10).wall(Tile.PULP, 8, 1, null, 0.0, 0.36, 0.72, 0.36, 0.84, 0.2, 0.84, -0.3).back().tint(0xFFFFFF);
            } else {
                cube(m, Tile.PULP, x, y + 0.12, z, i * 57, 1.0 + 0.4 * Tone.chance(i, salt, 4), color);
            }
        });
    }

    /** What a tool carries of a food without an own shape. */
    static void bite(Mesh.Maker m, String path, Serving serving, int[] colors, int number) {
        int main = colors[number % Math.min(2, colors.length)];
        int second = colors[(number + 1) % colors.length];
        switch (serving) {
            case SPOON -> {
                boolean dry = says(path, "rice pilaf pilav bulgur risotto couscous beans fasulye nohut cereal");
                m.tint(colors[0]).keep().scale(1.15, dry ? 0.6 : 0.30, 1.35).ball(dry ? Tile.GRAINS : Tile.PULP, 10, 5, 1.3).back();
                cube(m, Tile.PULP, 0.2, dry ? 0.75 : 0.40, 0.1, number * 40, 0.85, second);
            }
            case BREAD, PAN -> {
                if (serving == Serving.PAN) {
                    m.keep().scale(1.25, 0.55, 1.1).ball(Tile.EGGS, 9, 5, 1.35).back();
                } else {
                    m.tint(colors[0]).keep().scale(1.25, 0.5, 1.1).ball(Tile.YOGHURT, 9, 5, 1.35).back();
                }
            }
            case FORK_BOWL -> {
                if (says(path, "salad salata piyaz slaw greens")) {
                    bite(m, Dish.BOTANICAL_GARDEN_SALAD, number);
                } else {
                    m.tint(colors[0]).keep().scale(1.0, 0.8, 1.15).ball(Tile.NOODLES, 10, 6, 1.4).back();
                }
            }
            default -> {
                // Cut off with the fork: skin above, the inside at its sides
                int flesh = SoftFood.flesh(path);
                int inside = flesh == 0 ? Tone.mix(Tone.shade(main, 1.18), 0xFFF4E0, 0.16) : Tone.mix(flesh, main, 0.10);
                m.tint(main).slab(Tile.PULP, Tile.WHITE, 0.45, 0.75, -1.15, -1.1, -1.3, 0.8, -0.2, 1.25, 1.1, 0.9, 1.25, -0.8);
                m.tint(inside).slab(Tile.CUT, Tile.CUT, -0.7, 0.45, -1.15, -1.1, -1.3, 0.8, -0.2, 1.25, 1.1, 0.9, 1.25, -0.8);
            }
        }
        m.tint(0xFFFFFF);
    }

    // ---------------------------------------------------------------- helpers

    /** Places around the middle, the ones at the near right are gone first. x and z lie on a circle of 1. */
    private static void pieces(int count, double eaten, Spot spot) {
        int left = (int) Math.round(count * (1.0 - eaten));
        for (int i = count - left; i < count; i++) {
            double angle = Math.toRadians(45.0 + 360.0 * i / count);
            spot.at(i, Math.sin(angle), Math.cos(angle));
        }
    }

    /** Evenly over a circle, like the seeds of a sunflower. */
    private static void spread(int count, double radius, Spot spot) {
        for (int i = 0; i < count; i++) {
            double r = radius * Math.sqrt((i + 0.6) / count);
            double angle = i * 2.39996;
            spot.at(i, Math.sin(angle) * r, Math.cos(angle) * r);
        }
    }

    /** 1 where nothing was taken yet, 0 where all is gone, with a soft slope in between. */
    private static double left(double x, double z, double radius, double eaten) {
        if (eaten <= 0.0) {
            return 1.0;
        }
        double slope = 0.20;
        double order = 0.5 - (0.75 * x + 0.62 * z) / (2.0 * radius) + 0.018 * Math.sin(x * 1.3 + z * 0.8) + 0.014 * Math.cos(z * 2.4 - x);
        return Math.max(0.0, Math.min(1.0, (order - eaten * (1.0 + slope) + slope) / slope));
    }

    /** A pile between the ground and its surface. */
    private static void mound(Mesh.Maker m, Tile tile, double radius, double eaten, boolean near, Hill ground, Hill surface, Paint paint) {
        int rings = near ? 15 : 8;
        int parts = near ? 42 : 22;
        double[] p = new double[(parts + 1) * (rings + 1) * 3];
        double[] over = new double[(parts + 1) * (rings + 1)];
        for (int j = 0; j <= rings; j++) {
            for (int i = 0; i <= parts; i++) {
                double angle = 2.0 * Math.PI * (i % parts) / parts;
                double r = radius * j / rings;
                double x = Math.sin(angle) * r;
                double z = Math.cos(angle) * r;
                int k = j * (parts + 1) + i;
                double low = ground.at(x, z);
                over[k] = Math.max(0.0, surface.at(x, z) - low) * left(x, z, radius, eaten);
                p[k * 3] = x;
                p[k * 3 + 1] = low + over[k];
                p[k * 3 + 2] = z;
            }
        }
        boolean[] there = new boolean[parts * rings];
        int[] colors = new int[parts * rings];
        for (int j = 0; j < rings; j++) {
            for (int i = 0; i < parts; i++) {
                int k = j * (parts + 1) + i;
                there[j * parts + i] = Math.max(Math.max(over[k], over[k + 1]), Math.max(over[k + parts + 1], over[k + parts + 2])) > 0.03;
                colors[j * parts + i] = 0xFF000000 | paint.at((p[k * 3] + p[(k + parts + 2) * 3]) / 2.0, (p[k * 3 + 2] + p[(k + parts + 2) * 3 + 2]) / 2.0);
            }
        }
        m.net(tile, tile, parts, rings, true, false, 1e9, p, there, colors, null);
    }

    private static double bowlGround(double x, double z) {
        return Tableware.bowlFloor(Math.hypot(x, z)) + 0.02;
    }

    /** Hills and hollows of a loose pile. */
    private static double bumps(double x, double z, double size) {
        return size * (Math.sin(x * 1.7 + 0.6) * Math.cos(z * 1.9 - 0.4) + 0.6 * Math.sin(x * 3.1 - z * 2.3));
    }

    private static void leaf(Mesh.Maker m, double x, double y, double z, double turn, double size, double tilt) {
        double[] uv = {0, 0, 0, Tile.LEAF.h, Tile.LEAF.w, Tile.LEAF.h, Tile.LEAF.w, 0};
        double h = size / 2.0;
        double[] up = {0, 1, 0};
        m.keep().move(x, y, z).turn('y', turn).turn('x', tilt);
        m.quad(Tile.LEAF, new double[] {-h, 0, -h, -h, 0, h, h, 0, h, h, 0, -h}, uv, up, null);
        m.quad(Tile.LEAF, new double[] {-h, 0, h, -h, 0, -h, h, 0, -h, h, 0, h}, new double[] {0, Tile.LEAF.h, 0, 0, Tile.LEAF.w, 0, Tile.LEAF.w, Tile.LEAF.h}, up, null);
        m.back();
    }

    /** Leaves out what is not painted, so it can lie on something else. */
    private static void over(Mesh.Maker m, Tile tile, double radius, double y, double turn) {
        m.keep().turn('y', turn).disc(tile, 12, radius, y, true).back();
    }

    /** Half a lemon slice, upright, its middle at the origin. */
    private static void lemon(Mesh.Maker m, double size) {
        for (int side = 1; side >= -1; side -= 2) {
            m.keep().turn('y', side > 0 ? 0 : 180);
            m.quad(Tile.LEMON, new double[] {-size, size, 0.3, -size, 0, 0.3, size, 0, 0.3, size, size, 0.3}, new double[] {0, 0, 0, 7.5, 15, 7.5, 15, 0}, null, null);
            m.back();
        }
        m.tint(0xF2CC38).keep().turn('x', 90).round(Tile.PULP, false, 12, 2, 90, 270, null, size, 0.3, size, -0.3).back().tint(0xFFFFFF);
    }

    private static void cube(Mesh.Maker m, Tile tile, double x, double y, double z, double turn, double size, int color) {
        double h = size / 2.0;
        m.tint(color).keep().move(x, y, z).turn('y', turn).turn('x', turn % 23 - 11).box(tile, -h, -h, -h, h, h, h).back().tint(0xFFFFFF);
    }

    /** The surface of something wet, it climbs a little at the wall. */
    private static double liquid(Mesh.Maker m, double y, int color, boolean near) {
        double r = Tableware.bowlRadius(y) + 0.05;
        int sides = near ? Tableware.NEAR : Tableware.TABLE;
        m.tint(color).disc(Tile.BROTH, sides, r - 0.4, y, true);
        m.tint(Tone.shade(color, 0.90)).hollow(Tile.WHITE, sides, sides, null, r, y + 0.16, r - 0.4, y).tint(0xFFFFFF);
        return r;
    }

    private static double level(double eaten) {
        return Tableware.BOWL_FULL - 0.1 - 4.0 * eaten;
    }

    // ---------------------------------------------------------------- bowls

    private static void soup(Mesh.Maker m, double e, int color, Tile on, boolean near) {
        if (e < 0.999) {
            double y = level(e);
            double r = liquid(m, y, color, near);
            over(m, on, r * 0.92, y + 0.03, 0);
        }
        m.keep().move(-5.4, 6.7, -5.9).turn('y', 42).turn('x', -14);
        lemon(m, 1.9);
        m.back();
    }

    private static void tomatoSoup(Mesh.Maker m, double e, boolean near) {
        if (e >= 0.999) {
            return;
        }
        double y = level(e);
        double r = liquid(m, y, 0xE8622A, near);
        // Cream in a turn, toasted bread and a leaf
        for (int i = 0; i < 22; i++) {
            double angle = i * 0.42;
            double a = r * (0.10 + 0.026 * i);
            m.tint(0xFFF2DC).keep().move(Math.sin(angle) * a, y + 0.02, Math.cos(angle) * a).turn('y', Math.toDegrees(angle)).scale(1.5, 1.0, 0.8 - 0.02 * i);
            m.disc(Tile.WHITE, 6, 0.42, 0.0, true).back();
        }
        for (int i = 0; i < 4; i++) {
            double angle = 0.9 + i * 1.5;
            cube(m, Tile.CRUMB, Math.sin(angle) * r * 0.62, y + 0.25, Math.cos(angle) * r * 0.62, i * 37, 1.15, 0xE8B870);
        }
        leaf(m, 0.3, y + 0.10, -0.4, 30, 2.6, 6);
        leaf(m, 1.4, y + 0.14, 0.5, 150, 2.1, 9);
    }

    private static void lotusSoup(Mesh.Maker m, double e, boolean near) {
        if (e >= 0.999) {
            return;
        }
        double y = level(e);
        double r = liquid(m, y, 0xC69A64, near);
        for (int i = 0; i < 3; i++) {
            double angle = 0.5 + i * 2.1;
            m.keep().move(Math.sin(angle) * r * 0.48, y + 0.05 + 0.06 * i, Math.cos(angle) * r * 0.48).turn('y', i * 50).turn('x', 5);
            lotus(m, 1.95);
            m.back();
        }
        spread(7, r * 0.86, (i, x, z) -> m.tint(i % 2 == 0 ? 0x4E362C : 0x6A4A3A).keep().move(x, y + 0.05, z).turn('y', i * 70).turn('x', 8).scale(1.0, 1.0, 0.7)
                .wall(Tile.PULP, 7, 1, null, 0.0, 0.16, 0.62, 0.16, 0.66, 0.0).back());
        m.tint(0xFFFFFF);
        leaf(m, -0.6, y + 0.30, 0.8, 200, 2.0, 8);
    }

    /** A slice of lotus root with its holes. */
    private static void lotus(Mesh.Maker m, double r) {
        m.tint(0xF4E3C2).wall(Tile.PULP, 14, 1, null, 0.0, 0.34, r * 0.94, 0.34, r, 0.24, r, 0.0);
        for (int i = 0; i < 7; i++) {
            double angle = i * Math.PI / 3.0;
            double a = i == 6 ? 0.0 : r * 0.58;
            m.tint(0xB48A58).keep().move(Math.sin(angle) * a, 0.36, Math.cos(angle) * a).disc(Tile.WHITE, 6, r * 0.17, 0.0, true).back();
        }
        m.tint(0xFFFFFF);
    }

    private static void stew(Mesh.Maker m, double e, boolean near) {
        if (e >= 0.999) {
            return;
        }
        double y = level(e);
        double r = liquid(m, y, 0x9C6434, near);
        int[] colors = {0xE8842C, 0xE8C878, 0x8A5236, 0xE8842C, 0x8A5236, 0xE8C878, 0x74A848};
        spread((int) Math.round(15 * (1.0 - 0.5 * e)), r * 0.84, (i, x, z) -> {
            int color = colors[i % colors.length];
            if (color == 0xE8842C) {
                m.tint(color).keep().move(x, y + 0.12, z).turn('y', i * 40).turn('x', 12).wall(Tile.PULP, 8, 1, null, 0.0, 0.42, 0.78, 0.42, 0.86, 0.3, 0.86, -0.3).back();
            } else {
                cube(m, color == 0x8A5236 ? Tile.FIBRE : Tile.PULP, x, y + 0.18, z, i * 53, 1.35, color);
            }
        });
        m.tint(0xFFFFFF);
        for (int i = 0; i < 4; i++) {
            leaf(m, Math.sin(i * 1.9) * r * 0.45, y + 0.62, Math.cos(i * 1.9) * r * 0.45, i * 80, 1.9, 10);
        }
    }

    private static void custard(Mesh.Maker m, double e, boolean near) {
        mound(m, Tile.YOGHURT, 8.1, e, near, Dishes::bowlGround, (x, z) -> 6.25, (x, z) -> {
            double r = Math.hypot(x, z) + 0.5 * Math.sin(Math.atan2(x, z) * 5);
            return r < 3.6 ? 0xB06A28 : r < 4.6 ? 0xD89A48 : 0xF8E08C;
        });
        if (e < 0.6) {
            leaf(m, -0.8, 6.45, -1.0, 40, 2.0, 8);
            m.tint(0xE84A5C).keep().move(-1.9, 6.7, 0.1).ball(Tile.PULP, 7, 5, 0.7).back().tint(0xFFFFFF);
        }
    }

    private static void manti(Mesh.Maker m, double e, boolean near) {
        if (e >= 0.999) {
            return;
        }
        double y = level(e) - 0.35;
        double r = Tableware.bowlRadius(y) + 0.05;
        int sides = near ? Tableware.NEAR : Tableware.TABLE;
        m.disc(Tile.YOGHURT, sides, r - 0.5, y, true).hollow(Tile.YOGHURT, sides, 4, null, r, y + 0.25, r - 0.5, y);
        int count = (int) Math.round((near ? 30 : 14) * (1.0 - 0.45 * e));
        spread(count, r * 0.86, (i, x, z) -> {
            m.keep().move(x, y - 0.25 + 0.35 * Tone.chance(i, 1, 5), z).turn('y', i * 67).turn('x', 18 * Tone.chance(i, 2, 5) - 9).turn('z', 18 * Tone.chance(i, 3, 5) - 9).scale(near ? 0.86 : 1.1);
            dumpling(m, i, near);
            m.back();
        });
        // Butter runs between them and over them
        over(m, Tile.SWIRL, r * 0.92, y + 0.04, 0);
        spread(near ? 15 : 5, r * 0.72, (i, x, z) -> m.tint(i % 3 == 0 ? 0xF08A3C : 0xD2401A).keep().move(x, y + 0.80 + 0.35 * Tone.chance(i, 4, 5), z).turn('y', i * 40).scale(1.3, 1.0, 0.7)
                .hollow(Tile.WHITE, 6, 6, null, 0.50, -0.12, 0.0, 0.05).back());
        m.tint(0xFFFFFF);
    }

    /** A small bag of dough, pinched together at four corners. */
    private static void dumpling(Mesh.Maker m, int number, boolean near) {
        int color = Tone.shade(0xFFEDC4, 0.93 + 0.07 * Tone.chance(number, 7, 5));
        m.bend(angle -> 1.0 + 0.20 * Math.cos(Math.toRadians(angle * 4)));
        m.tint(color).wall(Tile.PULP, near ? 12 : 8, 1, new double[] {1, 1, 0.78, 1.0, 0.96, 0.85}, 0.0, 1.34, 0.42, 1.30, 0.30, 1.02, 0.86, 0.62, 1.05, 0.25, 0.80, -0.1);
        m.even().tint(0xFFFFFF);
    }

    private static void pilaf(Mesh.Maker m, double e, boolean near) {
        Hill top = (x, z) -> {
            double r = Math.hypot(x, z) / 8.15;
            return 6.0 + 2.5 * Math.sqrt(Math.max(0.0, 1.0 - r * r)) + bumps(x, z, 0.10);
        };
        mound(m, Tile.GRAINS, 8.15, e, near, Dishes::bowlGround, top, (x, z) -> 0xE8B85C);
        spread(near ? 40 : 14, 7.4, (i, x, z) -> {
            double k = left(x, z, 8.15, e);
            if (k < 0.5) {
                return;
            }
            double low = bowlGround(x, z);
            m.keep().move(x, low + (top.at(x, z) - low) * k, z);
            if (i % 4 == 0) {
                m.tint(0xF2DCA0).move(0, 0.12, 0).ball(Tile.PULP, 7, 5, 0.58);
            } else if (i % 4 == 1) {
                m.tint(i % 8 == 1 ? 0xD8401A : 0x5C9A38).turn('y', i * 50).box(Tile.PULP, -0.3, -0.1, -0.2, 0.3, 0.28, 0.2);
            } else {
                m.tint(0xF0CC7C).turn('y', i * 77).turn('z', 20).box(Tile.PULP, -0.42, -0.05, -0.12, 0.42, 0.2, 0.12);
            }
            m.back();
        });
        m.tint(0xFFFFFF);
        if (e < 0.4) {
            leaf(m, -0.7, 8.72, -0.6, 20, 2.6, 6);
            leaf(m, 0.6, 8.68, 0.4, 140, 2.2, 10);
        }
    }

    private static void salad(Mesh.Maker m, double e, boolean near) {
        Hill top = (x, z) -> 5.4 + 1.9 * Math.sqrt(Math.max(0.0, 1.0 - (x * x + z * z) / 66.0)) + bumps(x, z, 0.28);
        mound(m, Tile.PULP, 8.0, e, near, Dishes::bowlGround, top, (x, z) -> {
            double c = Tone.chance((int) (x * 1.1 + 40), (int) (z * 1.1 + 40), 4);
            return c < 0.35 ? 0x4C8A30 : c < 0.75 ? 0x68A83C : 0x8CC458;
        });
        spread(near ? 46 : 18, 7.5, (i, x, z) -> {
            double k = left(x, z, 8.0, e);
            if (k < 0.45) {
                return;
            }
            double low = bowlGround(x, z);
            double y = low + (top.at(x, z) - low) * k;
            switch (i % 9) {
                case 0, 4 -> m.tint(i % 2 == 0 ? 0xE8402C : 0xF08A3C).keep().move(x, y + 0.35, z).ball(Tile.PULP, 8, 5, 0.85).back();
                case 2 -> {
                    // A violet
                    for (int k2 = 0; k2 < 5; k2++) {
                        m.tint(0xA07AE8).keep().move(x, y + 0.45, z).turn('y', k2 * 72).move(0, 0, 0.45).turn('x', -12).disc(Tile.WHITE, 6, 0.42, 0, true).back();
                    }
                    m.tint(0xF8D048).keep().move(x, y + 0.5, z).disc(Tile.WHITE, 6, 0.2, 0.05, true).back();
                }
                case 6 -> m.tint(0xF4EBD8).keep().move(x, y + 0.2, z).turn('y', i * 40).turn('x', 14).wall(Tile.PULP, 9, 1, null, 0.0, 0.2, 0.85, 0.2, 0.95, 0.0).back();
                default -> leaf(m.tint(i % 2 == 0 ? 0xFFFFFF : 0xD8F0B0), x, y + 0.28, z, i * 61, 2.7, 14 - i % 5 * 7);
            }
            m.tint(0xFFFFFF);
        });
    }

    private static void sorbet(Mesh.Maker m, double e, boolean near) {
        if (e >= 0.999) {
            return;
        }
        liquid(m, 3.0 - 0.8 * e, 0xF7A8CC, near);
        pieces(3, e, (i, x, z) -> {
            m.tint(i == 1 ? 0xFFF2F8 : i == 2 ? 0xEE5AA2 : 0xF48ABF).keep().move(x * 3.0, 4.6, z * 3.0).ball(Tile.YOGHURT, near ? 16 : 10, near ? 9 : 6, 3.0);
            spread(near ? 16 : 6, 2.3, (k, a, b) -> m.tint(0x33202C).keep().move(a, Math.sqrt(9.0 - a * a - b * b), b).box(Tile.WHITE, -0.1, -0.08, -0.14, 0.1, 0.05, 0.14).back());
            m.back().tint(0xFFFFFF);
        });
        if (e < 0.34) {
            leaf(m, -0.2, 7.0, -0.6, 10, 2.8, 24);
        }
    }

    // ---------------------------------------------------------------- the pan

    private static void menemen(Mesh.Maker m, double e, boolean near) {
        Hill top = (x, z) -> 1.75 + 0.45 * Math.sqrt(Math.max(0.0, 1.0 - (x * x + z * z) / 60.0)) + bumps(x, z, 0.16);
        mound(m, Tile.EGGS, Tableware.PAN_RADIUS + 0.12, e, near, (x, z) -> Tableware.PAN_FLOOR + 0.02, top, (x, z) -> 0xFFFFFF);
        spread(near ? 24 : 10, 6.6, (i, x, z) -> {
            if (left(x, z, Tableware.PAN_RADIUS, e) < 0.7) {
                return;
            }
            m.keep().move(x, top.at(x, z), z).turn('y', i * 57);
            if (i % 3 == 0) {
                m.tint(i % 2 == 0 ? 0xFFF4DC : 0xFAD25A).scale(1.3, 0.55, 1.0).ball(Tile.YOGHURT, 7, 4, 0.72);
            } else if (i % 3 == 1) {
                // A ring of green pepper, cut open
                m.tint(0x6AAE40).round(Tile.WHITE, false, 9, 9, 0, 280, null, 0.62, 0.24, 0.66, -0.1).round(Tile.WHITE, true, 9, 9, 0, 280, null, 0.62, 0.24, 0.46, 0.22, 0.44, -0.1);
            } else {
                m.tint(0xD8381E).turn('x', 10).box(Tile.PULP, -0.5, -0.1, -0.36, 0.5, 0.30, 0.36);
            }
            m.back();
        });
        m.tint(0xFFFFFF);
        if (e < 0.5) {
            leaf(m, -1.6, 2.5, -1.4, 60, 2.3, 8);
        }
    }

    // ---------------------------------------------------------------- plates

    private static void pepper(Mesh.Maker m, double x, double z, int number, boolean near) {
        int color = number == 0 ? 0x74B43C : number == 1 ? 0xDC4628 : 0xF0A828;
        int sides = near ? 24 : 12;
        m.keep().move(x, Tableware.PLATE_FLOOR, z).turn('y', number * 50).turn('x', 3).scale(1.06);
        m.bend(angle -> 1.0 + 0.09 * Math.cos(Math.toRadians(angle * 4)));
        m.tint(color).wall(Tile.SKIN, sides, 4, new double[] {0.86, 1, 1, 1, 0.92, 0.74}, 1.42, 3.75, 1.78, 3.70, 2.08, 3.0, 2.02, 1.9, 1.72, 0.7, 1.2, 0.05);
        m.tint(Tone.shade(color, 0.72)).hollow(Tile.WHITE, sides, sides, null, 1.42, 3.75, 1.30, 3.2).even();
        // Rice with herbs and a little tomato swells over the edge
        m.tint(0xFFF0CE).wall(Tile.GRAINS, near ? 14 : 8, 2, null, 0.0, 4.55, 0.60, 4.45, 1.10, 4.10, 1.36, 3.55);
        for (int i = 0; i < 6; i++) {
            m.tint(i % 2 == 0 ? 0x4F9A3A : 0xD8481E).keep().turn('y', i * 61).move(0.72, 4.28, 0).turn('z', -28).box(Tile.WHITE, -0.16, 0, -0.12, 0.16, 0.18, 0.12).back();
        }
        // The lid leans on it
        m.keep().move(-0.95, 4.62, -0.75).turn('y', 38).turn('x', -34);
        m.bend(angle -> 1.0 + 0.08 * Math.cos(Math.toRadians(angle * 4)));
        m.tint(color).wall(Tile.SKIN, sides, 4, new double[] {0.8, 0.95, 1, 0.85}, 0.0, 0.30, 0.55, 0.42, 1.15, 0.28, 1.30, -0.05).tint(Tone.shade(color, 0.75)).disc(Tile.WHITE, sides, 1.30, -0.05, false).even();
        m.tint(0x4C7A2C).tube(Tile.WHITE, 5, 1, false, new double[] {0, 0.25, 0, 0.24}, new double[] {0.05, 0.8, 0, 0.18}, new double[] {0.32, 1.25, 0.1, 0.15}).back();
        m.back().tint(0xFFFFFF);
    }

    /** One diamond, its long side along z. */
    private static void baklava(Mesh.Maker m) {
        m.tint(0xE6D2B4).slab(Tile.FLAKY, Tile.LAYERS, 0.0, 1.85, 0.0, -2.55, -1.62, 0.0, 0.0, 2.55, 1.62, 0.0);
        m.tint(0xFFFFFF).slab(Tile.FLAKY, Tile.FLAKY, 1.85, 2.05, 0.0, -2.2, -1.38, 0.0, 0.0, 2.2, 1.38, 0.0);
        over(m, Tile.SPRINKLE, 1.5, 2.07, 30);
        m.keep().move(0, 2.03, 0).scale(0.9, 1.0, 1.25).wall(Tile.NUTS, 9, 1, null, 0.0, 0.62, 0.40, 0.50, 0.72, 0.22, 0.90, 0.0).back();
    }

    private static void kunefe(Mesh.Maker m, double e, boolean near) {
        int sides = near ? Tableware.NEAR : Tableware.TABLE;
        // Its own plate of tin, with syrup on it
        m.tint(0xFFFFFF).disc(Tile.TIN, sides, 6.5, 1.0, true);
        m.hollow(Tile.WHITE, sides, sides, new double[] {1.0, 0.9}, 7.05, 1.5, 6.5, 1.0).tint(0xC4C8D0).wall(Tile.WHITE, sides, sides, null, 7.05, 1.5, 6.2, 0.6);
        m.tint(0xE09428).disc(Tile.BROTH, sides, 6.1, 1.04, true).tint(0xFFFFFF);
        double from = 360.0 * e;
        double[] outline = {0.0, 2.95, 5.2, 2.95, 5.55, 2.7, 5.6, 1.05};
        m.keep().turn('y', -15);
        m.disc(Tile.THREADS, sides, from, 360, 5.2, 2.95, true);
        m.round(Tile.THREADS, false, sides, 4, from, 360, new double[] {1.0, 0.95, 0.80}, 5.2, 2.95, 5.55, 2.7, 5.6, 1.05);
        if (e > 0.0) {
            m.cut(Tile.MELT, from, true, outline).cut(Tile.MELT, 360, false, outline);
            // Cheese that did not let go
            for (int i = 0; i < 5; i++) {
                double r = 1.5 + i * 0.85;
                double a = Math.toRadians(from);
                double b = Math.toRadians(from - 9.0 - 26.0 * Tone.chance(i, 1, 8) * 3.0 / (r + 1.0));
                double y = 1.7 + 0.5 * Tone.chance(i, 2, 8);
                m.tint(0xFFF4DA).tube(Tile.WHITE, 4, 1, false, new double[] {Math.sin(a) * r, y, Math.cos(a) * r, 0.16}, new double[] {Math.sin((a + b) / 2) * r, 1.32, Math.cos((a + b) / 2) * r, 0.10},
                        new double[] {Math.sin(b) * r, 1.08, Math.cos(b) * r, 0.13}).tint(0xFFFFFF);
            }
        }
        if (e < 0.6) {
            // Cream and nuts, further to the side that is eaten last
            m.keep().turn('y', 255).move(0, 2.95, e > 0.3 ? 2.9 : 0.8);
            over(m, Tile.SPRINKLE, e > 0.3 ? 2.2 : 3.7, 0.04, 20);
            m.keep().move(0, 0.1, 0).scale(1.0, 0.62, 1.0).ball(Tile.YOGHURT, 12, 6, 1.35).back();
            m.keep().move(0, 0.92, 0).scale(0.7, 0.5, 0.7).wall(Tile.NUTS, 7, 1, null, 0.0, 0.5, 0.5, 0.35, 0.8, 0.0).back();
            m.back();
        }
        m.back();
    }

    private static void lahmacun(Mesh.Maker m, double e, boolean near) {
        int sides = near ? Tableware.NEAR : Tableware.TABLE;
        double from = 360.0 * e;
        double y = 1.62;
        m.keep().turn('y', -15);
        m.bend(angle -> 1.0 + 0.02 * Math.sin(Math.toRadians(angle * 5)) + 0.015 * Math.cos(Math.toRadians(angle * 9)));
        m.disc(Tile.PITA, sides, from, 360, 7.0, y, true);
        m.round(Tile.DOUGH, false, sides, 6, from, 360, new double[] {1.0, 0.85}, 7.0, y, 6.9, y - 0.42).even();
        double[] outline = {0.0, y, 7.0, y, 6.9, y - 0.42};
        if (e > 0.0) {
            m.tint(0xE8C48C).cut(Tile.DOUGH, from, true, outline).cut(Tile.DOUGH, 360, false, outline).tint(0xFFFFFF);
        }
        m.back();
        if (e < 0.7) {
            for (int i = 0; i < 4; i++) {
                leaf(m, -3.3 + 1.1 * (i % 2), y + 0.12 + 0.12 * i, -2.6 + 0.8 * i, 40 + i * 85, 2.6, 10);
            }
        }
        m.keep().move(-2.3, y + 0.05, -4.3).turn('y', 15).turn('x', -38);
        lemon(m, 1.7);
        m.back();
    }

    /** Rolled up with parsley and onions, its lower half in paper. Stands upright. */
    private static void roll(Mesh.Maker m, double eaten) {
        double top = 6.4 - 10.6 * eaten;
        double wide = 2.15 - 0.35 * (6.4 - top) / 13.0;
        m.keep().scale(1.0, 1.0, 0.88);
        // The last turn of the dough ends in an edge
        m.bend(angle -> angle < 345 ? 1.0 + 0.11 * angle / 345 : 1.0);
        double low = Math.min(top - 0.4, -1.2);
        m.keep().turn('y', -30).wall(Tile.DOUGH, 24, 2, new double[] {0.92, 1.0, 1.0}, wide - 0.12, top, wide, top - 0.2, 1.9, low);
        m.disc(Tile.ROLL, 24, wide - 0.1, top - 0.02, true).back();
        for (int i = 0; i < 4; i++) {
            double angle = 0.7 + i * 1.7;
            m.keep().move(Math.sin(angle) * wide * 0.45, top + 0.55, Math.cos(angle) * wide * 0.45).turn('y', i * 95).turn('x', 90);
            leaf(m, 0, 0, 0, 0, 1.9, 0);
            m.back();
            m.tint(0xF4E6EE).keep().move(Math.sin(angle + 0.8) * wide * 0.55, top, Math.cos(angle + 0.8) * wide * 0.55).turn('z', 18 - 12 * i).box(Tile.WHITE, -0.09, -0.3, -0.2, 0.09, 0.75, 0.2).back().tint(0xFFFFFF);
        }
        double edge = Math.min(top - 0.3, -0.6);
        m.tint(0xF7F3EA).wall(Tile.GLAZE, 24, 3, new double[] {1.0, 1.0, 0.9}, 2.28, edge, 2.12, -4.0, 1.86, -6.7);
        m.tint(0xE8E2D4).hollow(Tile.WHITE, 24, 24, null, 2.28, edge, 2.05, edge - 0.8);
        if (edge > -2.0) {
            m.tint(0x2F58B6).wall(Tile.WHITE, 24, 24, null, 2.30, edge - 0.55, 2.29, edge - 0.85).tint(0xD4472E).wall(Tile.WHITE, 24, 24, null, 2.285, edge - 1.1, 2.28, edge - 1.25);
        }
        m.tint(0xDAD4C6).wall(Tile.GLAZE, 24, 3, null, 1.86, -6.7, 0.0, -6.7).even().back().tint(0xFFFFFF);
    }

    /** Two strands of dough around each other, closed to a ring. Upright, the first bite is taken around the angle first (180 is the top). */
    private static void simit(Mesh.Maker m, double first, double eaten, boolean near) {
        int parts = near ? 60 : 30;
        int around = near ? 8 : 6;
        double from = first + 180.0 * eaten;
        double to = first + 360.0 - 180.0 * eaten;
        int count = Math.max(2, (int) Math.round(parts * (to - from) / 360.0));
        boolean whole = eaten <= 0.0;
        for (int strand = 0; strand < 2; strand++) {
            double[][] line = new double[whole ? count : count + 1][];
            for (int i = 0; i < line.length; i++) {
                double angle = Math.toRadians(from + (to - from) * i / count);
                double twist = angle * 5.0 + strand * Math.PI;
                double r = 5.0 + 0.62 * Math.cos(twist);
                line[i] = new double[] {Math.sin(angle) * r, -Math.cos(angle) * r, 0.62 * Math.sin(twist), 1.12};
            }
            m.tube(Tile.SESAME, around, whole ? 5 : Math.max(1, (int) Math.round(5 * (1.0 - eaten))), whole, line);
            for (int end = 0; !whole && end < 2; end++) {
                // White inside where it was bitten off
                double[] a = end == 0 ? line[0] : line[count];
                double[] b = end == 0 ? line[1] : line[count - 1];
                double far = Math.max(1e-6, Math.sqrt((a[0] - b[0]) * (a[0] - b[0]) + (a[1] - b[1]) * (a[1] - b[1]) + (a[2] - b[2]) * (a[2] - b[2])));
                double[][] cap = new double[3][];
                for (int i = 0; i < 3; i++) {
                    double out = (i == 0 ? 0.0 : i == 1 ? 0.14 : 0.20) / far;
                    cap[i] = new double[] {a[0] + (a[0] - b[0]) * out, a[1] + (a[1] - b[1]) * out, a[2] + (a[2] - b[2]) * out, i == 0 ? 1.12 : i == 1 ? 0.92 : 0.01};
                }
                m.tint(0xF8E8C4).tube(Tile.CUT, around, 1, false, cap).tint(0xFFFFFF);
            }
        }
    }

    private static void strawberry(Mesh.Maker m, int number) {
        m.keep().turn('y', number * 70).turn('x', 14);
        m.tint(0xE02C3C).wall(Tile.PULP, 10, 1, new double[] {1.12, 1.05, 1.0, 0.85}, 0.0, 1.75, 0.42, 1.52, 0.86, 0.85, 0.80, 0.0);
        for (int i = 0; i < 9; i++) {
            double y = 0.45 + 0.42 * (i % 3);
            m.tint(0xFFE08A).keep().turn('y', i * 40 + (i % 3) * 20).move(0, y, 0.88 - 0.12 * (i % 3) * (i % 3)).box(Tile.WHITE, -0.05, -0.09, -0.04, 0.05, 0.09, 0.05).back();
        }
        m.back().tint(0xFFFFFF);
    }

    private static void tart(Mesh.Maker m, double e, boolean star, boolean near) {
        int sides = near ? 48 : 24;
        double from = 360.0 * e;
        double[] shell = {5.6, 2.3, 5.3, 2.35, 5.0, 2.1};
        double[] outline = {0.0, 2.05, 5.0, 2.05, 5.05, 2.3, 5.6, 2.3, 4.9, 0.5};
        int filling = star ? 0xFBE28A : 0xFFFCF4;
        m.keep().turn('y', -15);
        m.bend(angle -> 1.0 + 0.022 * Math.cos(Math.toRadians(angle * 24)));
        m.round(Tile.CRUST, false, sides, 6, from, 360, new double[] {1.05, 0.9}, 5.6, 2.3, 4.9, 0.5);
        m.tint(0xFFE2B0).round(Tile.DOUGH, true, sides, 6, from, 360, null, shell).even();
        m.tint(filling).disc(Tile.YOGHURT, sides, from, 360, 5.02, 2.1, true);
        if (e > 0.0) {
            m.tint(0xF2D8A0).cut(Tile.CUT, from, true, outline).cut(Tile.CUT, 360, false, outline);
        }
        m.tint(0xFFFFFF);
        for (int i = 0; i < 9; i++) {
            double angle = i < 6 ? 30 + 60 * i : 60 + 120 * (i - 6);
            double r = i < 6 ? 3.7 : 1.45;
            if (angle < from + 14) {
                continue;
            }
            m.keep().turn('y', angle).move(0, 2.08, r);
            if (star) {
                star(m, i < 6 ? 1.35 : 1.2);
            } else {
                strawberry(m, i);
            }
            m.back();
        }
        m.back();
    }

    /** A slice of starfruit. */
    private static void star(Mesh.Maker m, double size) {
        double[] top = new double[20];
        for (int i = 0; i < 10; i++) {
            // Against the clock when seen from above
            double angle = Math.toRadians(180 + 36 * i);
            double r = i % 2 == 0 ? size : size * 0.48;
            top[i * 2] = Math.sin(angle) * r;
            top[i * 2 + 1] = Math.cos(angle) * r;
        }
        for (int i = 0; i < 5; i++) {
            int a = i * 2;
            int b = (a + 1) % 10;
            int c = (a + 9) % 10;
            m.tint(0xF6D23A).quad(Tile.PULP, new double[] {0, 0.42, 0, top[c * 2], 0.36, top[c * 2 + 1], top[a * 2], 0.36, top[a * 2 + 1], top[b * 2], 0.36, top[b * 2 + 1]},
                    new double[] {12, 12, 6, 18, 12, 23, 18, 18}, new double[] {0, 1, 0}, new double[] {1.1, 1, 0.92, 1});
            for (int k = 0; k < 2; k++) {
                int one = k == 0 ? c : a;
                int two = k == 0 ? a : b;
                m.tint(0xE2B428).quad(Tile.PULP, new double[] {top[one * 2], 0.36, top[one * 2 + 1], top[one * 2], 0, top[one * 2 + 1], top[two * 2], 0, top[two * 2 + 1], top[two * 2], 0.36, top[two * 2 + 1]},
                        new double[] {0, 0, 0, 2, 5, 2, 5, 0}, null, null);
            }
        }
        m.tint(0xFFFFFF);
    }

    private static void pancakes(Mesh.Maker m, double e, boolean near) {
        int sides = near ? 30 : 16;
        double from = 360.0 * e;
        double y = Tableware.PLATE_FLOOR;
        m.keep().turn('y', -15);
        for (int i = 0; i < 3; i++) {
            double r = 5.1 - 0.12 * i;
            double[] outline = {0.0, y + 1.05, r - 0.35, y + 1.05, r, y + 0.72, r, y + 0.3, r - 0.35, y};
            int layer = i;
            m.bend(angle -> 1.0 + 0.025 * Math.sin(Math.toRadians(angle * 3 + layer * 100)));
            m.tint(0xDC9A50).disc(Tile.DOUGH, sides, from, 360, r - 0.35, y + 1.05, true);
            m.tint(0xE8B064).round(Tile.WHITE, false, sides, sides, from, 360, new double[] {0.95, 1.18, 1.18, 0.8}, r - 0.35, y + 1.05, r, y + 0.72, r, y + 0.3, r - 0.35, y);
            if (e > 0.0) {
                m.tint(0xF8E2AC).cut(Tile.CUT, from, true, outline).cut(Tile.CUT, 360, false, outline);
            }
            m.even();
            y += 1.0;
        }
        y += 0.06;
        // Syrup runs over the edge, butter melts on it
        m.bend(angle -> 1.0 + 0.20 * Math.sin(Math.toRadians(angle * 3 + 40)) + 0.10 * Math.cos(Math.toRadians(angle * 5)));
        m.tint(0xD07C1C).disc(Tile.BROTH, sides, from, 360, 3.6, y + 0.04, true).even();
        if (e < 0.5) {
            m.tint(0xFCE68C).keep().turn('y', 230).move(0, y + 0.05, e > 0.0 ? 2.0 : 0.6).turn('y', 20).box(Tile.PULP, -1.0, 0, -0.9, 1.0, 0.75, 0.9).back();
        }
        for (int i = 0; i < 8; i++) {
            double angle = 25 + 43 * i;
            if (angle > from + 8) {
                berry(m, Math.sin(Math.toRadians(angle)) * (2.6 + i % 3 * 0.7), y + 0.45, Math.cos(Math.toRadians(angle)) * (2.6 + i % 3 * 0.7), i, BERRY, 0.62);
            }
        }
        m.back().tint(0xFFFFFF);
    }

    private static void berry(Mesh.Maker m, double x, double y, double z, int number, int color, double size) {
        m.tint(color).keep().move(x, y, z).turn('y', number * 50).turn('x', 20).ball(Tile.PULP, 9, 6, size);
        m.tint(Tone.shade(color, 0.55)).hollow(Tile.WHITE, 5, 5, null, size * 0.42, size * 0.93, 0.0, size * 0.96).back().tint(0xFFFFFF);
    }

    private static void crumble(Mesh.Maker m, double e, boolean near) {
        int sides = near ? Tableware.NEAR : Tableware.TABLE;
        // A white dish out of the oven, full of dark fruit below the crumbs
        m.tint(0xFFFFFF).wall(Tile.GLAZE, sides, 6, new double[] {1, 0.95, 0.85}, 6.3, 2.7, 6.0, 1.6, 5.6, 0.5).hollow(Tile.GLAZE, sides, 6, new double[] {1, 0.95, 0.75}, 6.3, 2.7, 5.95, 2.7, 5.5, 0.8);
        m.tint(0xA04C78).disc(Tile.BROTH, sides, 5.5, 0.82, true).tint(0xFFFFFF);
        Hill top = (x, z) -> 2.5 + 0.8 * Math.sqrt(Math.max(0.0, 1.0 - (x * x + z * z) / 34.0)) + bumps(x, z, 0.18);
        mound(m, Tile.GRAINS, 5.85, e, near, (x, z) -> 0.84 + 4.2 * Math.max(0.0, Math.hypot(x, z) - 5.42), top, (x, z) -> {
            double c = Tone.chance((int) (x * 1.2 + 40), (int) (z * 1.2 + 40), 6);
            return left(x, z, 5.85, e) < 0.97 ? 0x7A3480 : c < 0.5 ? 0xE8BA78 : 0xF4D094;
        });
        spread(near ? 13 : 6, 4.8, (i, x, z) -> {
            if (left(x, z, 5.85, e) > 0.8) {
                berry(m, x, top.at(x, z) + 0.15, z, i, i % 2 == 0 ? 0x5A2468 : 0x7A3488, 0.60);
            }
        });
    }

    private static void cake(Mesh.Maker m, double e) {
        // A slice, its tip to the front. Bites come from the tip
        double tip = 4.4 - 7.6 * e;
        double y = Tableware.PLATE_FLOOR;
        double wide = 3.3;
        double back = -4.4;
        double at = wide * (1.0 - (tip - back) / 8.8);
        double[] base = e <= 0.0 ? new double[] {-wide, back, 0.0, tip, wide, back} : new double[] {-wide, back, -at, tip, at, tip, wide, back};
        for (int i = 0; i < 2; i++) {
            m.tint(0xD89A54).slab(Tile.DOUGH, Tile.CUT, y, y + 1.35, base);
            m.tint(i == 0 ? 0xFFF4DC : 0xE8A440).slab(Tile.YOGHURT, Tile.YOGHURT, y + 1.35, y + 1.72, base);
            y += 1.72;
        }
        m.tint(0xFFFFFF);
        for (int i = 0; i < 3; i++) {
            double z = -3.2 + 2.3 * i;
            if (z < tip - 1.2) {
                m.keep().move(i == 1 ? 0.5 : -0.4, y, z).turn('y', i * 70).scale(0.62 - 0.10 * i);
                fig(m, false, false);
                m.back();
            }
        }
    }

    /** Half a fig, its cut side up. */
    private static void fig(Mesh.Maker m, boolean stuffed, boolean near) {
        int sides = near ? 16 : 10;
        m.bend(angle -> 1.0 + 0.22 * Math.max(0.0, -Math.cos(Math.toRadians(angle))));
        m.tint(0x6C2E62).wall(Tile.PULP, sides, 2, new double[] {1.25, 1.0, 0.8}, 1.9, 1.35, 1.75, 0.6, 1.0, 0.0);
        m.tint(0xF2DCC0).hollow(Tile.WHITE, sides, sides, null, 1.9, 1.35, 1.62, 1.42);
        m.tint(0xD8506A).hollow(Tile.PULP, sides, 2, new double[] {1.1, 0.8}, 1.62, 1.42, 0.0, 1.20).even();
        if (stuffed) {
            m.tint(0xFFF6E4).keep().move(0, 1.3, 0).wall(Tile.YOGHURT, sides, 1, null, 0.0, 1.0, 0.35, 0.82, 0.85, 0.45, 1.1, 0.0).back();
            m.keep().move(0.1, 2.15, 0).scale(0.8).wall(Tile.NUTS, 7, 1, null, 0.0, 0.45, 0.4, 0.3, 0.6, 0.0).back();
        } else {
            for (int i = 0; i < 14; i++) {
                double angle = i * 2.4;
                double r = 1.25 * Math.sqrt((i + 1) / 14.0);
                m.tint(0xF8D888).keep().move(Math.sin(angle) * r, 1.24 + 0.10 * r, Math.cos(angle) * r).turn('y', i * 40).box(Tile.WHITE, -0.07, -0.02, -0.12, 0.07, 0.09, 0.12).back();
            }
            // Honey
            m.tint(0xF0A830).keep().move(0.5, 1.42, 0.4).scale(1.0, 0.4, 0.6).ball(Tile.WHITE, 8, 4, 0.55).back();
        }
        m.tint(0xFFFFFF);
    }

    private static void roast(Mesh.Maker m, double e, boolean near) {
        // Potatoes and herbs stay to the end, slices of the meat go one by one
        double y = Tableware.PLATE_FLOOR;
        int sides = near ? 18 : 10;
        double end = 4.6 - 8.4 * e;
        m.keep().move(0, y + 2.1, 0).turn('y', 62).turn('x', 90);
        m.bend(angle -> 1.0 + 0.07 * Math.cos(Math.toRadians(angle * 2 + 30)));
        double[] full = {0.0, 4.6, 1.2, 4.3, 2.0, 3.3, 2.35, 1.6, 2.3, -0.4, 1.9, -2.2, 1.2, -3.6, 0.7, -4.2};
        double[] outline = new double[full.length + 4];
        int n = 0;
        if (e > 0.0) {
            double r = 2.3;
            for (int i = 2; i < full.length; i += 2) {
                if (full[i + 1] <= end && full[i - 1] > end) {
                    r = full[i] + (full[i - 2] - full[i]) * (end - full[i + 1]) / (full[i - 1] - full[i + 1]);
                }
            }
            m.tint(0xD88A6A).disc(Tile.FIBRE, sides, r * 0.90, end, true).tint(0x8E4422).hollow(Tile.WHITE, sides, sides, null, r, end, r * 0.90, end);
            outline[n++] = r;
            outline[n++] = end;
        }
        for (int i = 0; i < full.length; i += 2) {
            if (full[i + 1] < end - 0.05 || e <= 0.0) {
                outline[n++] = full[i];
                outline[n++] = full[i + 1];
            }
        }
        m.dye((angle, high) -> Tone.shade(0xA8522A, 1.0 + 0.22 * Math.cos(Math.toRadians(angle - 180)) + 0.06 * Math.sin(high * 3))).wall(Tile.FIBRE, sides, 3, null, java.util.Arrays.copyOf(outline, n)).even();
        // The bone
        m.tint(0xF6ECD8).tube(Tile.PULP, 7, 1, false, new double[] {0, -3.9, 0, 0.5}, new double[] {0, -5.6, 0, 0.42}, new double[] {0, -5.9, 0, 0.6}, new double[] {0, -6.3, 0, 0.5});
        for (int i = -1; i <= 1; i += 2) {
            m.keep().move(0.42 * i, -6.25, 0).ball(Tile.PULP, 7, 5, 0.62).back();
        }
        m.back();
        for (int i = 0; i < 5; i++) {
            double angle = Math.toRadians(-40 + 48 * i - (i > 2 ? 150 : 0) + 180);
            m.tint(i % 2 == 0 ? 0xF0CC70 : 0xE8842C).keep().move(Math.sin(angle) * 4.6, y + 0.7, Math.cos(angle) * 4.6).turn('y', i * 70).scale(1.0, 0.8, 1.35).ball(Tile.PULP, 9, 6, 0.95).back();
        }
        m.tint(0xFFFFFF);
        for (int i = 0; i < 5; i++) {
            leaf(m, 3.4 - i * 0.7, y + 0.35 + 0.1 * i, 3.2 + 0.5 * (i % 2), i * 77, 2.4, 12);
        }
    }
}
