/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Checks the curves of the hand for every way of eating.
 * In: EatingCurve, BiteStyle and Dish. Out: failed tests for jumps, wild values and wrong guesses.
 * INVARIANT: runs without the game.
 */
package woldan.chloris.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class EatingAnimationCurveTest {
    private static final int STEPS = 4000;

    private static double[] values(EatingCurve.Pose pose) {
        return new double[] {pose.raise(), pose.x(), pose.y(), pose.z(), pose.pitch(), pose.yaw(), pose.roll(), pose.scale(), pose.nudge()};
    }

    @ParameterizedTest
    @EnumSource(BiteStyle.class)
    void staysWithinBounds(BiteStyle style) {
        double[] least = {0.0, -0.1, -0.1, -0.1, -20.0, -20.0, -25.0, 0.4, -2.0};
        double[] most = {1.1, 0.1, 0.12, 0.12, 100.0, 20.0, 25.0, 1.0 + 1e-9, 2.0};
        for (double force : new double[] {0.0, 1.0, 1.5}) {
            for (int i = 0; i <= STEPS; i++) {
                double[] now = values(EatingCurve.pose(style, (double) i / STEPS, force));
                for (int k = 0; k < now.length; k++) {
                    assertTrue(Double.isFinite(now[k]) && now[k] >= least[k] - 1e-9 && now[k] <= most[k], style + " value " + k + " is " + now[k] + " at " + i);
                }
            }
        }
    }

    /** No jump in the place and none in the speed: halving the step must halve the largest change of both. */
    @ParameterizedTest
    @EnumSource(BiteStyle.class)
    void isSmooth(BiteStyle style) {
        for (int k = 0; k < 9; k++) {
            assertTrue(largest(style, k, STEPS * 2, 1) <= largest(style, k, STEPS, 1) * 0.6 + 1e-9, style + " value " + k + " jumps");
            assertTrue(largest(style, k, STEPS * 2, 2) * 2 <= largest(style, k, STEPS, 2) * 1.2 + 1e-7, style + " value " + k + " has a kink");
        }
    }

    private static double largest(BiteStyle style, int k, int steps, int order) {
        double largest = 0.0;
        double before = values(EatingCurve.pose(style, 0.0, 1.0))[k];
        double speed = 0.0;
        for (int i = 1; i <= steps; i++) {
            double now = values(EatingCurve.pose(style, (double) i / steps, 1.0))[k];
            double change = now - before;
            largest = Math.max(largest, Math.abs(order == 1 ? change : i == 1 ? 0.0 : change - speed));
            before = now;
            speed = change;
        }
        return largest;
    }

    @ParameterizedTest
    @EnumSource(BiteStyle.class)
    void startsAtTheSideAndArrivesBeforeTheFirstBite(BiteStyle style) {
        EatingCurve.Pose start = EatingCurve.pose(style, 0.0, 1.0);
        assertEquals(0.0, start.raise(), 1e-9);
        assertEquals(1.0, start.scale(), 1e-9);
        assertEquals(1.0, EatingCurve.pose(style, style.moment(0), 1.0).raise(), 0.05);
        assertEquals(1.0, EatingCurve.pose(style, 1.0, 1.0).raise(), 0.01);
    }

    @ParameterizedTest
    @EnumSource(BiteStyle.class)
    void everyBiteTakesSomething(BiteStyle style) {
        double before = -1.0;
        for (int i = 0; i < style.bites(); i++) {
            assertTrue(style.moment(i) > (i == 0 ? 0.1 : style.moment(i - 1) + 0.1) && style.moment(i) < 0.95);
            double gone = EatingCurve.eaten(style, style.moment(i));
            assertTrue(gone > before);
            before = gone;
        }
        assertEquals(1.0, EatingCurve.eaten(style, 1.0), 1e-9);
    }

    @ParameterizedTest
    @EnumSource(BiteStyle.class)
    void survivesNonsense(BiteStyle style) {
        for (double progress : new double[] {-5.0, 7.0, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            for (double force : new double[] {-1.0, 99.0, Double.NaN}) {
                for (double value : values(EatingCurve.pose(style, progress, force))) {
                    assertTrue(Double.isFinite(value) && Math.abs(value) < 120.0);
                }
            }
        }
    }

    @Test
    void namesTellTheStyle() {
        assertEquals(BiteStyle.SOUP_BOWL, BiteStyle.guess("rabbit_stew", false));
        assertEquals(BiteStyle.SOUP_BOWL, BiteStyle.guess("beetroot_soup", false));
        assertEquals(BiteStyle.SOFT_PASTRY, BiteStyle.guess("pumpkin_pie", false));
        assertEquals(BiteStyle.SOFT_PASTRY, BiteStyle.guess("sweet_berry_cheesecake", false));
        assertEquals(BiteStyle.JUICY_FRUIT, BiteStyle.guess("melon_slice", false));
        assertEquals(BiteStyle.JUICY_FRUIT, BiteStyle.guess("glow_berries", false));
        assertEquals(BiteStyle.CRUNCHY_SOLID, BiteStyle.guess("golden_carrot", false));
        assertEquals(BiteStyle.CRUNCHY_SOLID, BiteStyle.guess("cooked_beef", false));
        assertEquals(BiteStyle.HOT_DRINK_TEA, BiteStyle.guess("honey_bottle", true));
        assertTrue(BiteStyle.warm("mushroom_stew") && !BiteStyle.warm("steak"));
    }

    @Test
    void theKitchenIsBigAndFair() {
        int dishes = 0;
        for (Dish dish : Dish.values()) {
            dishes += dish.petals() ? 0 : 1;
            assertTrue(dish.nutrition <= 12 && dish.saturation <= 1.0F, dish + " is too strong");
            assertTrue((dish.comfort == null) == (dish.seconds == 0) && dish.seconds <= 300, dish.path);
            assertTrue(!dish.hot || dish.style.liquid(), dish + " steams without a cup or bowl");
        }
        assertTrue(dishes >= 30, "only " + dishes);
    }
}
