/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Checks how players seen from outside hold their food.
 * In: TableArms with every serving, both hands and many looks. Out: failed tests for hands out of reach, jumps and forks beside the mouth.
 * INVARIANT: runs without the game.
 */
package woldan.chloris.core;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class TableArmsTest {
    private static final double[] TOUCH = {0.0, 2.0, 1.0};

    private static TableArms.Body body(double yaw, double pitch) {
        return new TableArms.Body(new double[] {6, -2, 0}, new double[] {-6, -2, 0}, new double[] {0, 0, 0}, yaw, pitch);
    }

    private static double far(double[] a, double[] b) {
        return Math.sqrt((a[0] - b[0]) * (a[0] - b[0]) + (a[1] - b[1]) * (a[1] - b[1]) + (a[2] - b[2]) * (a[2] - b[2]));
    }

    private static TableArms.Stance at(Serving serving, double progress, double side, TableArms.Body body) {
        BiteStyle style = serving.drink() ? BiteStyle.HOT_DRINK_TEA : BiteStyle.CRUNCHY_SOLID;
        MealCurve.Move move = MealCurve.move(serving, style, progress);
        double eaten = (double) move.taken() / serving.bites(style);
        return serving == Serving.HAND ? TableArms.fruit(move, eaten, side, body, new double[] {side * 6, -11, -3})
                : TableArms.meal(serving, move, eaten, true, side, body, 0.0, TOUCH);
    }

    @Test
    void anglesLeadToTheHand() {
        double[] shoulder = {6, -2, 0};
        for (double[] way : new double[][] {{0, -1, 0}, {-0.3, -0.5, -0.8}, {0.4, 0.3, -0.8}, {-0.6, 0.6, -0.5}, {0.2, -0.9, 0.3}}) {
            double[] hand = TableArms.unit(way[0], way[1], way[2]);
            for (int i = 0; i < 3; i++) {
                hand[i] = shoulder[i] + hand[i] * TableArms.REACH;
            }
            double[] angles = TableArms.angles(shoulder, hand);
            assertArrayEquals(hand, TableArms.hand(shoulder, angles[0], angles[1], 0.0), 1.0E-6);
        }
        // Leaning out moves the right hand away from the body, which is a positive roll in the game
        assertTrue(TableArms.hand(shoulder, 0.0, 0.0, 0.5)[0] > 6.0);
    }

    @ParameterizedTest
    @EnumSource(Serving.class)
    void theHandCanBeWhereItIsDrawn(Serving serving) {
        for (double side : new double[] {1.0, -1.0}) {
            for (double yaw = -30; yaw <= 30; yaw += 15) {
                for (double pitch = -30; pitch <= 30; pitch += 15) {
                    TableArms.Body body = body(yaw, pitch);
                    for (double p = 0.2; p < 0.9; p += 0.02) {
                        TableArms.Stance stance = at(serving, p, side, body);
                        double reach = far(stance.eats(), side > 0 ? body.right() : body.left());
                        // A fist is four pixels wide, so the thing is still in it with the head turned far away
                        assertEquals(TableArms.REACH, reach, 1.6, serving + " side " + side + " yaw " + yaw + " pitch " + pitch + " at " + p);
                    }
                }
            }
        }
    }

    @ParameterizedTest
    @EnumSource(Serving.class)
    void nothingJumps(Serving serving) {
        for (double side : new double[] {1.0, -1.0}) {
            TableArms.Stance before = at(serving, 0.0, side, body(10, -10));
            for (int i = 1; i <= 2000; i++) {
                TableArms.Stance now = at(serving, i / 2000.0, side, body(10, -10));
                // A fruit moves up and a glass leans further with every bite or sip, all else follows its curve
                double most = serving == Serving.HAND ? 1.4 : serving.drink() ? 1.0 : 0.6;
                assertTrue(far(before.eats(), now.eats()) < most, serving + " hand at " + i + ": " + far(before.eats(), now.eats()));
                assertTrue(far(before.thing(), now.thing()) < most, serving + " thing at " + i + ": " + far(before.thing(), now.thing()));
                assertTrue(far(before.dish(), now.dish()) < 0.4, serving + " dish at " + i);
                before = now;
            }
        }
    }

    @ParameterizedTest
    @EnumSource(value = Serving.class, names = {"FORK", "FORK_BOWL", "SPOON", "BREAD", "PAN"})
    void theForkMeetsTheMouth(Serving serving) {
        BiteStyle style = BiteStyle.CRUNCHY_SOLID;
        for (int bite = 0; bite < serving.bites(style); bite++) {
            for (double pitch = -40; pitch <= 40; pitch += 20) {
                TableArms.Body body = body(20, pitch);
                TableArms.Stance stance = at(serving, serving.moment(style, bite), 1.0, body);
                assertTrue(far(stance.thing(), body.at(0, 2, -4.6, 0)) < 1.0, serving + " bite " + bite);
            }
        }
    }

    @Test
    void theLeftHandIsAMirror() {
        for (Serving serving : Serving.values()) {
            double[] right = at(serving, 0.5, 1.0, body(0, 0)).eats();
            double[] left = at(serving, 0.5, -1.0, body(0, 0)).eats();
            assertArrayEquals(new double[] {-right[0], right[1], right[2]}, left, 1.0E-9, serving.name());
        }
    }
}
