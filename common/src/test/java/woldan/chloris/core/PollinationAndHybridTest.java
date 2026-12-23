/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Tests of pollination: which flowers breed, what spreads, and the list of insects.
 * INVARIANT: every hybrid has parents that grow in the wild.
 */
package woldan.chloris.core;

import static org.junit.jupiter.api.Assertions.*;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class PollinationAndHybridTest {
    @Test
    void everyHybridHasOnePairOfWildParents() {
        Set<Flora> children = EnumSet.noneOf(Flora.class);
        int pairs = 0;
        for (Flora one : Flora.values()) {
            for (Flora other : Flora.values()) {
                Flora child = Pollination.hybrid(one, other);
                assertEquals(child, Pollination.hybrid(other, one));
                if (child != null) {
                    assertTrue(child.hybrid());
                    assertFalse(one.hybrid() || other.hybrid());
                    assertNotEquals(one, other);
                    children.add(child);
                    pairs++;
                }
            }
        }
        assertEquals(8, pairs);
        for (Flora flora : Flora.values()) {
            assertEquals(flora.hybrid(), children.contains(flora));
        }
    }

    @Test
    void parentsShareTheGroundOfTheirChild() {
        assertEquals(Flora.Soil.WATER, Pollination.hybrid(Flora.GOLDEN_LOTUS, Flora.PINK_WATER_LILY).soil);
        assertEquals(Flora.Soil.GROUND, Pollination.hybrid(Flora.BLACK_ROSE, Flora.BLUEBELL).soil);
    }

    @Test
    void theRollDecides() {
        List<Flora> near = List.of(Flora.MARIGOLD, Flora.BLUEBELL);
        assertEquals(Flora.ROYAL_INDIGO_ROSE, Pollination.visit(Flora.BLACK_ROSE, near, 1, 0.04, 0.05, 0.9, 0.1));
        assertNull(Pollination.visit(Flora.BLACK_ROSE, near, 1, 0.05, 0.05, 0.9, 0.1));
        assertEquals(Flora.BLACK_ROSE, Pollination.visit(Flora.BLACK_ROSE, near, 1, 0.5, 0.05, 0.05, 0.1));
        assertNull(Pollination.visit(Flora.BLACK_ROSE, List.of(), 1, 0.0, 1.0, 0.9, 0.1));
        assertNull(Pollination.visit(Flora.BLACK_ROSE, near, 1, 0.0, 0.0, 0.0, 0.0));
    }

    @Test
    void meadowsDoNotGrowWithoutEnd() {
        assertNotNull(Pollination.visit(Flora.MARIGOLD, List.of(), Pollination.CROWD - 1, 1, 0, 0, 1));
        assertNull(Pollination.visit(Flora.MARIGOLD, List.of(), Pollination.CROWD, 1, 0, 0, 1));
    }

    @Test
    void rarePlantsDoNotSpread() {
        for (Flora flora : Flora.values()) {
            if (flora.hybrid() || flora.light > 0) {
                assertFalse(Pollination.spreads(flora), flora.path);
            }
        }
        assertFalse(Pollination.spreads(Flora.VENUS_FLYTRAP));
        assertTrue(Pollination.spreads(Flora.LAVENDER));
    }

    @Test
    void insectsKeepTheirNumbers() {
        assertEquals(1, Insect.Order.FLY.count());
        assertTrue(Insect.Order.BUTTERFLY.count() >= 8);
        assertEquals(3, Insect.Order.MOTH.count());
        Set<String> paths = new HashSet<>();
        for (Insect insect : Insect.values()) {
            assertTrue(paths.add(insect.path));
            assertSame(insect, insect.order.get(insect.variant()));
        }
        assertSame(Insect.LUNA_MOTH, Insect.Order.MOTH.get(3));
        assertSame(Insect.STARRY_MOTH, Insect.Order.MOTH.get(-1));
    }

    @Test
    void dayAndNight() {
        assertTrue(Insect.active(Insect.Order.BUTTERFLY, 6000, false));
        assertFalse(Insect.active(Insect.Order.BUTTERFLY, 18000, false));
        assertFalse(Insect.active(Insect.Order.BUTTERFLY, 6000, true));
        assertTrue(Insect.active(Insect.Order.MOTH, 18000, false));
        assertFalse(Insect.active(Insect.Order.MOTH, 6000, false));
    }
}
