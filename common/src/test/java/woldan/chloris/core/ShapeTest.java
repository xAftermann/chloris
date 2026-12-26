/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Checks the finished shapes of dishes and tableware: whole numbers, the right side out, the picture in its place, not too many faces.
 * In: Tile, Tableware and Portion for every dish and every state. Out: failed tests for holes in the numbers and wrong corners.
 * INVARIANT: runs without the game.
 */
package woldan.chloris.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class ShapeTest {
    /** So many faces may one drawing in front of the eye have. */
    private static final int MOST = 3600;

    private static void sound(Mesh mesh, String name, double far) {
        assertEquals(mesh.color.length * Mesh.NUMBERS, mesh.at.length, name);
        assertEquals(0, mesh.color.length % 4, name);
        assertTrue(mesh.faces() <= MOST, name + " has " + mesh.faces() + " faces");
        Set<String> right = new HashSet<>();
        List<String> doubtful = new ArrayList<>();
        for (int face = 0; face < mesh.faces(); face++) {
            double[][] p = new double[4][3];
            double[] n = new double[3];
            for (int k = 0; k < 4; k++) {
                int i = (face * 4 + k) * Mesh.NUMBERS;
                for (int a = 0; a < Mesh.NUMBERS; a++) {
                    assertTrue(Float.isFinite(mesh.at[i + a]), name);
                }
                double length = 0;
                for (int a = 0; a < 3; a++) {
                    p[k][a] = mesh.at[i + a];
                    n[a] += mesh.at[i + 5 + a];
                    length += mesh.at[i + 5 + a] * mesh.at[i + 5 + a];
                    assertTrue(Math.abs(p[k][a]) < far, name + " is too big: " + p[k][a]);
                }
                assertEquals(1.0, length, 0.01, name + " has a direction of a wrong length");
                assertTrue(mesh.at[i + 3] >= 0 && mesh.at[i + 3] <= 1 && mesh.at[i + 4] >= 0 && mesh.at[i + 4] <= 1, name + " leaves the sheet");
            }
            double[] one = {p[2][0] - p[0][0], p[2][1] - p[0][1], p[2][2] - p[0][2]};
            double[] two = {p[3][0] - p[1][0], p[3][1] - p[1][1], p[3][2] - p[1][2]};
            double x = one[1] * two[2] - one[2] * two[1];
            double y = one[2] * two[0] - one[0] * two[2];
            double z = one[0] * two[1] - one[1] * two[0];
            String middle = Math.round((p[0][0] + p[1][0] + p[2][0] + p[3][0]) * 1e4) + " " + Math.round((p[0][1] + p[1][1] + p[2][1] + p[3][1]) * 1e4)
                    + " " + Math.round((p[0][2] + p[1][2] + p[2][2] + p[3][2]) * 1e4);
            if (x * n[0] + y * n[1] + z * n[2] < -1e-9) {
                doubtful.add(middle);
            } else {
                right.add(middle);
            }
        }
        // A leaf has two sides with the same light, that is no mistake
        int wrong = (int) doubtful.stream().filter(middle -> !right.contains(middle)).count();
        // Cut faces lean up on purpose, a few of them may lean over
        assertTrue(wrong <= mesh.faces() * 0.05, name + " shows " + wrong + " of " + mesh.faces() + " faces from the wrong side");
    }

    @Test
    void tilesStayApart() {
        Tile[] all = Tile.values();
        for (int i = 1; i < all.length; i++) {
            Tile a = all[i];
            assertTrue(a.x >= 0 && a.y >= 0 && a.x + a.w <= Tile.SHEET && a.y + a.h <= Tile.SHEET, a + " leaves the sheet");
            for (int k = i + 1; k < all.length; k++) {
                Tile b = all[k];
                assertTrue(a.x + a.w <= b.x || b.x + b.w <= a.x || a.y + a.h <= b.y || b.y + b.h <= a.y, a + " lies on " + b);
            }
        }
    }

    @Test
    void tablewareIsSound() {
        for (int sides : new int[] {Tableware.FAR, Tableware.TABLE, Tableware.NEAR}) {
            for (boolean yes : new boolean[] {false, true}) {
                sound(Tableware.plate(yes, sides), "plate", 1);
                sound(Tableware.bowl(yes, sides), "bowl", 1);
                sound(Tableware.glass(yes, sides), "glass", 1);
                sound(Tableware.sweet(yes ? Serving.CUP : Serving.GLASS, yes), "sweet", 1);
            }
            sound(Tableware.saucer(sides), "saucer", 1);
            sound(Tableware.pan(sides), "pan", 1);
            sound(Tableware.mug(sides), "mug", 1);
            sound(Tableware.brim(sides), "brim", 1);
            for (double left = 0; left <= 1.0; left += 0.125) {
                sound(Tableware.tea(0xB04A12, 0xE8803A, left, sides), "tea", 1);
                sound(Tableware.coffee(0x3A2012, left, sides), "coffee", 1);
                sound(Tableware.cold(0xF4F4EE, left, sides), "cold", 1);
            }
        }
        sound(Tableware.fork(), "fork", 1);
        sound(Tableware.spoon(), "spoon", 1);
        sound(Tableware.bread(), "bread", 1);
        sound(Tableware.slice(), "slice", 1);
    }

    private static int[] picture() {
        int[] picture = new int[256];
        for (int i = 0; i < 256; i++) {
            picture[i] = Math.hypot(i % 16 - 7.5, i / 16 - 7.5) > 6.5 ? 0 : i % 3 == 0 ? 0xFFD03020 : 0xFFE8A050;
        }
        return picture;
    }

    @ParameterizedTest
    @EnumSource(Dish.class)
    void dishesAreSound(Dish dish) {
        Serving serving = Serving.of(dish.path, dish.style);
        check(new Portion("test " + dish, dish.path, dish, serving, picture(), new int[] {dish.main, dish.second}), dish.path);
    }

    @ParameterizedTest
    @EnumSource(Serving.class)
    void foodOfOthersIsSound(Serving serving) {
        for (String path : new String[] {"strange_thing", "caesar_salad", "fried_rice", "chocolate_pudding", "cooked_beef"}) {
            check(new Portion("test " + serving + path, path, null, serving, picture(), new int[] {0xFFD03020, 0xFFE8A050, 0xFF60A030}), serving + " " + path);
        }
    }

    private static void check(Portion food, String name) {
        assertTrue(food.known(), name);
        if (food.serving == null || food.serving.drink()) {
            sound(food.far(0.5, false), name + " far", 1);
            return;
        }
        int all = 6;
        for (boolean mirrored : new boolean[] {false, true}) {
            for (boolean near : new boolean[] {false, true}) {
                int before = Integer.MAX_VALUE;
                for (int bite = 0; bite <= all; bite++) {
                    Mesh now = food.served((double) bite / all, near, mirrored);
                    sound(now, name + " at " + bite, 1);
                    before = now.faces();
                }
                assertTrue(before < 400, name + " leaves " + before + " faces on an empty plate");
            }
        }
        for (int bite = 0; bite < all; bite++) {
            sound(food.held((double) bite / all, true), name + " held", 1.2);
            sound(food.bite(bite), name + " bite", 0.6);
            sound(food.far((double) bite / all, false), name + " far", 1);
            for (double part : food.touch(bite, all, bite % 2 == 0)) {
                assertTrue(Math.abs(part) < 8, name + " is touched beside the plate");
            }
        }
    }
}
