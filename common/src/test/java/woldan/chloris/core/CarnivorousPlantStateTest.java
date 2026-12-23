/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Tests of the plants that move: jaws of the flytrap, fluid of the pitcher, resin, dew, folding leaves and the night.
 * In: TrapPhase, PlantRules and the times in ChlorisConfig. Out: failed tests for a plant that gets stuck or overflows.
 * INVARIANT: runs without the game, the times are the ones the blocks hand to the clock of the game.
 */
package woldan.chloris.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

class CarnivorousPlantStateTest {
    /** Open, snapping, four quarters of the meal, opening, resting and open again, in exactly this order. */
    @Test
    void aMealRunsThroughEveryState() {
        TrapPhase[] way = {TrapPhase.SNAP_HALF, TrapPhase.SNAP_SHUT, TrapPhase.DIGEST_1, TrapPhase.DIGEST_2, TrapPhase.DIGEST_3,
            TrapPhase.DIGEST_4, TrapPhase.OPENING, TrapPhase.RESTING, TrapPhase.OPEN};
        TrapPhase phase = TrapPhase.OPEN.touched(true);
        for (int i = 0; i < way.length; i++) {
            assertSame(way[i], phase, "step " + i);
            phase = phase.next();
        }
        assertSame(TrapPhase.OPEN, TrapPhase.OPEN.next());
    }

    /** The jaws never jump from open to shut, and they move with every step of the meal. */
    @Test
    void theJawsMoveStepByStep() {
        for (boolean prey : new boolean[] {true, false}) {
            int before = TrapPhase.OPEN.jaws;
            for (TrapPhase phase = TrapPhase.OPEN.touched(prey); phase != TrapPhase.OPEN; phase = phase.next()) {
                assertEquals(1, Math.abs(phase.jaws - before), prey + " " + phase);
                assertTrue(!phase.digesting() || phase.jaws >= 2, phase + " eats with an open mouth");
                before = phase.jaws;
            }
            assertEquals(TrapPhase.OPEN.jaws, before);
        }
    }

    @Test
    void aMealLastsAsLongAsTheSettingsSay() {
        for (double roll : new double[] {0.0, 0.5, 1.0}) {
            int digest = ChlorisConfig.digestTicks(roll);
            assertTrue(digest >= 60 * 20 && digest <= 90 * 20, "a meal of " + digest);
            int all = 0;
            for (TrapPhase phase = TrapPhase.SNAP_HALF; phase != TrapPhase.OPEN; phase = phase.next()) {
                all += phase.ticks(digest, 100);
            }
            assertEquals(digest + 6 + 12 + 100, all, 4);
        }
    }

    /** Nothing can wake a trap that is busy, whatever the length of the meal and of the rest. */
    @ParameterizedTest
    @ValueSource(ints = {-5, 0, 1, 3, 100000})
    void aBusyTrapAlwaysHasAClock(int length) {
        for (TrapPhase phase : TrapPhase.values()) {
            assertEquals(phase == TrapPhase.OPEN, phase.ticks(length, length) == 0, phase.toString());
            if (phase != TrapPhase.OPEN) {
                assertSame(phase, phase.touched(true));
                assertSame(phase, phase.touched(false));
                assertNotSame(phase, phase.next());
            }
        }
    }

    @ParameterizedTest
    @EnumSource(TrapPhase.class)
    void everyPhaseLeadsBackToOpen(TrapPhase start) {
        TrapPhase phase = start;
        for (int i = 0; phase != TrapPhase.OPEN; i++) {
            assertTrue(i < TrapPhase.values().length, start + " never opens");
            assertTrue(phase.ticks(3, 0) > 0, phase + " has no length");
            phase = phase.next();
        }
        assertSame(start, TrapPhase.of(start.ordinal()));
    }

    @Test
    void preyIsDigestedAndPlayersAreNot() {
        TrapPhase phase = TrapPhase.OPEN.touched(true);
        assertEquals(6, phase.ticks(1200, 100) + phase.next().ticks(1200, 100));
        int digest = 0;
        int dew = 0;
        for (; phase != TrapPhase.OPEN; phase = phase.next()) {
            digest += phase.digesting() ? phase.ticks(1200, 100) : 0;
            dew += phase.leavesDew() ? 1 : 0;
            assertSame(phase, phase.touched(true));
        }
        assertEquals(1200, digest);
        assertEquals(1, dew);
        for (phase = TrapPhase.OPEN.touched(false); phase != TrapPhase.OPEN; phase = phase.next()) {
            assertFalse(phase.digesting() || phase.leavesDew());
        }
    }

    @ParameterizedTest
    @CsvSource({"0,false", "6000,false", "12499,false", "12500,true", "18000,true", "23299,true", "23300,false", "42000,true", "-6000,true"})
    void nightFollowsTheClock(long time, boolean night) {
        assertEquals(night, PlantRules.night(time));
    }

    @Test
    void aPitcherFillsOneStepAtATime() {
        int fluid = 0;
        for (int wanted : new int[] {1, 2, 3, 3}) {
            fluid = PlantRules.pitcher(fluid, true, 0.99);
            assertEquals(wanted, fluid);
        }
        assertEquals(1, PlantRules.pitcher(1, false, 0.5));
        assertEquals(2, PlantRules.pitcher(1, false, 0.1));
        assertEquals(2, PlantRules.sundew(1, 0.0));
        assertEquals(1, PlantRules.sundew(1, 0.5));
    }

    @Test
    void theBellFillsAtDawnAndInTheRain() {
        assertEquals(1, PlantRules.bell(0, false, 23000));
        assertEquals(1, PlantRules.bell(0, false, 24000 * 7 + 100));
        assertEquals(0, PlantRules.bell(0, false, 12000));
        assertEquals(2, PlantRules.bell(1, true, 12000));
        assertEquals(PlantRules.BELL_FULL, PlantRules.bell(PlantRules.BELL_FULL, true, 0));
    }

    /** The shy plant opens again after about seven seconds. */
    @Test
    void shyLeavesOpenAgain() {
        assertEquals(7 * 20, PlantRules.FOLD_TICKS);
        assertTrue(PlantRules.RING_TICKS > 0 && PlantRules.SATED_TICKS > 0);
    }

    @Test
    void levelsStayInRange() {
        for (int level = -1; level <= 5; level++) {
            for (double roll : new double[]{0.0, 0.2, 0.9}) {
                for (boolean rain : new boolean[]{true, false}) {
                    int fluid = PlantRules.pitcher(level, rain, roll);
                    int water = PlantRules.bell(level, rain, (long) (roll * 24000));
                    int resin = PlantRules.sundew(level, roll);
                    assertTrue(fluid >= 0 && fluid <= PlantRules.FULL && resin >= 0 && resin <= PlantRules.FULL);
                    assertTrue(water >= 0 && water <= PlantRules.BELL_FULL);
                }
            }
        }
        assertEquals(1, PlantRules.hydrangea(3, 1));
        assertEquals(-1, PlantRules.hydrangea(0, 2));
        assertEquals(0, PlantRules.hydrangea(2, 2));
    }
}
