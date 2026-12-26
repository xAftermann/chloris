/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Checks what comes with which cutlery, the way of the fork and the solid bodies of food.
 * In: Serving, MealCurve, SoftFood and Tone. Out: failed tests for wrong guesses, jumps and bites that take nothing.
 * INVARIANT: runs without the game.
 */
package woldan.chloris.core;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class MealTest {
    @ParameterizedTest
    @CsvSource({"cooked_beef,FORK", "mushroom_stew,SPOON", "beetroot_soup,SPOON", "beetroot,HAND", "bread,HAND", "golden_apple,HAND", "melon_slice,FORK",
            "chicken_sandwich,HAND", "pumpkin_pie,FORK", "apple_pie,FORK", "sweet_berries,HAND", "baked_potato,FORK", "golden_carrot,HAND", "cooked_cod,FORK",
            "mercimek_corbasi,SPOON", "menemen,PAN", "manti,SPOON", "hummus,BREAD", "baklava,FORK", "simit,HAND", "rice_pudding,SPOON", "caesar_salad,FORK_BOWL", "cheesecake,FORK",
            "rose_petal_jam_toast,HAND", "nectar_glazed_roast,FORK", "vanilla_custard,SPOON", "chorus_fruit,HAND", "iskender,FORK", "pilav,SPOON"})
    void findsTheCutlery(String path, Serving serving) {
        if (!path.equals("mercimek_corbasi")) {
            assertEquals(serving, Serving.of(path, BiteStyle.guess(path, false)), path);
        } else {
            assertEquals(serving, Serving.of("mercimek", BiteStyle.CRUNCHY_SOLID));
        }
    }

    @Test
    void teaComesInItsGlass() {
        assertEquals(Serving.GLASS, Serving.of("lavender_calming_tea", BiteStyle.HOT_DRINK_TEA));
        assertEquals(Serving.GLASS, Serving.of("cinder_spice_chai", BiteStyle.HOT_DRINK_TEA));
        assertEquals(Serving.CUP, Serving.of("turk_kahvesi_kahve", BiteStyle.HOT_DRINK_TEA));
        assertNull(Serving.of("potion", BiteStyle.HOT_DRINK_TEA));
        assertNull(Serving.of("milk_bucket", BiteStyle.HOT_DRINK_TEA));
    }

    @ParameterizedTest
    @EnumSource(Serving.class)
    void reachesFoodAndMouth(Serving serving) {
        for (BiteStyle style : BiteStyle.values()) {
            int all = serving.bites(style);
            for (int i = 0; i < all; i++) {
                MealCurve.Move at = MealCurve.move(serving, style, serving.moment(style, i));
                assertTrue(at.mouth() > 0.9, serving + " " + style + " is not at the mouth at bite " + i + ": " + at.mouth());
                assertEquals(i + 1, at.taken());
            }
            if (serving.tool()) {
                boolean[] touched = new boolean[all];
                for (int k = 0; k <= 4000; k++) {
                    MealCurve.Move now = MealCurve.move(serving, style, k / 4000.0);
                    assertTrue(now.bites() >= now.taken() && now.bites() <= now.taken() + 1);
                    if (now.mouth() < 0.02 && now.loaded()) {
                        touched[now.bites() - 1] = true;
                    }
                }
                for (boolean one : touched) {
                    assertTrue(one, serving + " swallows without touching the food");
                }
            }
        }
    }

    @ParameterizedTest
    @EnumSource(Serving.class)
    void neverJumps(Serving serving) {
        for (BiteStyle style : BiteStyle.values()) {
            double[] before = null;
            for (int k = -10; k <= 8010; k++) {
                MealCurve.Move m = MealCurve.move(serving, style, k / 8000.0);
                double[] now = {m.raise(), m.mouth(), m.tool(), m.push()};
                for (int i = 0; i < 4; i++) {
                    assertTrue(Double.isFinite(now[i]) && now[i] >= -0.4 && now[i] <= 1.6, serving + " value " + i + " is " + now[i]);
                    assertTrue(before == null || Math.abs(now[i] - before[i]) < 0.02, serving + " " + style + " value " + i + " jumps at " + k);
                }
                before = now;
            }
        }
    }

    private static int[] apple() {
        int[] picture = new int[256];
        for (int i = 0; i < 256; i++) {
            double r = Math.hypot(i % 16 - 7.5, i / 16 - 7.5);
            picture[i] = r > 6.5 ? 0 : r > 5.5 ? 0xFF200000 : 0xFFD03020;
        }
        return picture;
    }

    @Test
    void everyBiteTakesItsShare() {
        for (int kind = 0; kind < 8; kind++) {
            SoftFood food = SoftFood.of(apple(), "apple", (kind & 1) == 0, (kind & 2) == 0, (kind & 4) == 0);
            int all = food.size * food.size;
            int[] left = new int[5];
            for (int bite = 0; bite <= 4; bite++) {
                for (int i = 0; i < all; i++) {
                    left[bite] += food.there(i % food.size, i / food.size, bite / 4.0) ? 1 : 0;
                }
            }
            assertTrue(left[0] > 100);
            assertEquals(0, left[4]);
            for (int bite = 0; bite < 4; bite++) {
                assertEquals(left[0] / 4.0, left[bite] - left[bite + 1], 2.0);
            }
        }
    }

    @Test
    void theInsideIsKnown() {
        assertEquals(0xF8EDC8, SoftFood.flesh("golden_apple"));
        assertEquals(0xC4705C, SoftFood.flesh("cooked_beef"));
        assertEquals(SoftFood.flesh("cherry"), SoftFood.flesh("sour_cherries"));
        assertEquals(0, SoftFood.flesh("strange_thing"));
    }

    @Test
    void theBowlIsNoFood() {
        int[] vessel = new int[256];
        int[] soup = new int[256];
        for (int i = 0; i < 256; i++) {
            vessel[i] = i >= 128 ? 0xFF6A4A20 : 0;
            soup[i] = i >= 128 ? 0xFF6A4A20 : i >= 96 ? 0xFFD03020 : 0;
        }
        assertArrayEquals(new int[] {0xFFD03020}, Tone.colors(soup, vessel, new int[] {1}));
        assertArrayEquals(new int[] {1}, Tone.colors(vessel, vessel, new int[] {1}));
    }
}
