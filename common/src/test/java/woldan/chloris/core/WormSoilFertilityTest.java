/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Tests of worm soil: feeding, cap, speed of growth, water, harvest, save and network text.
 * INVARIANT: no class of the game is needed here.
 */
package woldan.chloris.core;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Random;
import org.junit.jupiter.api.Test;

class WormSoilFertilityTest {
    private static final long WORM = 20 * 1200;
    private static final long CAP = 60 * 1200;

    @Test
    void wormsAddTimeUpToTheCap() {
        long end = 0;
        for (int i = 1; i <= 3; i++) {
            assertTrue(WormRules.hungry(1000, end, WORM, CAP));
            end = WormRules.feed(1000, end, WORM, CAP);
            assertEquals(1000 + i * WORM, end);
        }
        assertFalse(WormRules.hungry(1000, end, WORM, CAP));
        assertEquals(1000 + CAP, WormRules.feed(1000, end, WORM, CAP));
    }

    @Test
    void oldTimeDoesNotCount() {
        assertEquals(50_000 + WORM, WormRules.feed(50_000, 10, WORM, CAP));
    }

    @Test
    void growthIsAsManyTimesFasterAsTheSettingSays() {
        Random random = new Random(7);
        for (double multiplier : new double[] {2.0, 2.5, 3.0}) {
            long boosts = 0;
            int steps = 200_000;
            for (int i = 0; i < steps; i++) {
                boosts += WormRules.boosts(9, multiplier, 3, random.nextDouble());
            }
            double usual = 9.0 * 3 * WormRules.STEP / 4096 * steps;
            assertEquals(multiplier - 1, boosts / usual, 0.02);
        }
    }

    @Test
    void workStaysSmall() {
        assertEquals(0, WormRules.boosts(0, 3, 3, 0));
        assertEquals(0, WormRules.boosts(500, 3, 0, 0));
        assertTrue(WormRules.boosts(1000, 3, 3, 0) <= 30);
        assertTrue(WormRules.boosts(100, 3, 1_000_000, 0) <= 200);
    }

    @Test
    void onlyRipeCropsGiveMore() {
        assertTrue(WormRules.ripe(7, 7));
        assertFalse(WormRules.ripe(6, 7));
        assertFalse(WormRules.ripe(0, 0));
    }

    @Test
    void rainAndFortuneBringWorms() {
        assertEquals(0.12, WormRules.wormChance(0.12, false, 0), 1e-9);
        assertTrue(WormRules.wormChance(0.12, true, 0) > WormRules.wormChance(0.12, false, 0));
        assertTrue(WormRules.wormChance(0.12, false, 3) > WormRules.wormChance(0.12, false, 1));
        assertEquals(1.0, WormRules.wormChance(0.9, true, 3));
    }

    @Test
    void waterStays() {
        assertTrue(WormRules.keepsWater(0.1));
        assertFalse(WormRules.keepsWater(0.9));
    }

    @Test
    void ledgerForgetsWhatIsOver() {
        WormLedger ledger = new WormLedger();
        ledger.put(1, 10, 100);
        ledger.put(1, 11, 200);
        ledger.put(2, 20, 100);
        ledger.put(1, 10, 150);
        assertEquals(3, ledger.size());
        assertEquals(150, ledger.end(1, 10));
        assertFalse(ledger.expire(99));
        assertTrue(ledger.expire(150));
        assertEquals(1, ledger.size());
        assertEquals(1, ledger.chunks().size());
        assertEquals(11, ledger.chunks().get(1L).pick(0.999999));
        assertTrue(ledger.remove(1, 11));
        assertFalse(ledger.remove(1, 11));
        assertTrue(ledger.chunks().isEmpty());
    }

    @Test
    void ledgerSurvivesTheSave() {
        WormLedger ledger = new WormLedger();
        for (int i = 0; i < 50; i++) {
            ledger.put(i % 4, i * 1000L - 7, 5000 + i);
        }
        long[] data = ledger.save();
        WormLedger again = WormLedger.load(data);
        assertEquals(50, again.size());
        assertEquals(5049, again.end(1, 48_993));
        assertEquals(49, WormLedger.load(java.util.Arrays.copyOf(data, data.length - 1)).size());
        assertEquals(0, WormLedger.load(new long[0]).size());
    }

    @Test
    void versionFollowsTheShapeOnly() {
        WormLedger ledger = new WormLedger();
        ledger.put(1, 10, 100);
        int version = ledger.chunks().get(1L).version();
        ledger.put(1, 10, 900);
        assertEquals(version, ledger.chunks().get(1L).version());
        ledger.put(1, 11, 900);
        assertNotEquals(version, ledger.chunks().get(1L).version());
    }

    @Test
    void codeKeepsEveryPlace() {
        StringBuilder text = new StringBuilder();
        int[] heights = {-2048, -64, 0, 63, 319, 2031};
        for (int y : heights) {
            for (int i = 0; i < 256; i++) {
                SoilCode.write(text, i & 15, y, i >> 4);
            }
        }
        String code = text.toString();
        assertEquals(heights.length * 256, SoilCode.count(code));
        for (int i = 0; i < SoilCode.count(code); i++) {
            assertEquals(i & 15, SoilCode.x(code, i));
            assertEquals(i % 256 >> 4, SoilCode.z(code, i));
            assertEquals(heights[i / 256], SoilCode.y(code, i));
        }
        assertTrue(code.chars().noneMatch(c -> Character.isSurrogate((char) c)));
        assertTrue(SoilCode.MOST * 2 <= 32767);
    }
}
