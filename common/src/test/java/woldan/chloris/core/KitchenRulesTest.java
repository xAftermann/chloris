/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Checks the numbers of the kitchen without a game.
 * In: KitchenRules, Dish and Serving. Out: failed tests for lost glasses, mixed up plates and wrong cutlery.
 * INVARIANT: no class of the game.
 */
package woldan.chloris.core;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.Map;
import org.junit.jupiter.api.Test;

class KitchenRulesTest {
    /** Six glasses and two cups, then the pot is empty and not a step further. */
    @Test
    void everyGlassIsPouredOnce() {
        int glasses = 0;
        for (int fill = KitchenRules.SAMOVAR_FULL; KitchenRules.glasses(fill) > 0; fill = KitchenRules.poured(fill, KitchenRules.SAMOVAR_LAST)) {
            assertEquals(6 - glasses++, KitchenRules.glasses(fill));
        }
        assertEquals(6, glasses);
        int cups = 0;
        for (int fill = KitchenRules.CEZVE_FOAM; KitchenRules.cups(fill) > 0; fill = KitchenRules.poured(fill, KitchenRules.CEZVE_LAST)) {
            assertEquals(2 - cups++, KitchenRules.cups(fill));
        }
        assertEquals(2, cups);
        assertEquals(0, KitchenRules.glasses(KitchenRules.SAMOVAR_DRAWS) + KitchenRules.cups(KitchenRules.CEZVE_COFFEE));
    }

    @Test
    void theNearestPlateComesFirst() {
        for (int seat = 0; seat < KitchenRules.SEATS; seat++) {
            int[] order = KitchenRules.nearest(KitchenRules.seatX(seat) * 0.2, KitchenRules.seatZ(seat) * 0.2);
            assertEquals(seat, order[0]);
            assertEquals(3 - seat, order[3]);
            assertArrayEquals(new int[] {0, 1, 2, 3}, Arrays.stream(order).sorted().toArray());
        }
    }

    @Test
    void bitesDoNotTouchTheOtherPlates() {
        int packed = 0;
        for (int seat = 0; seat < KitchenRules.SEATS; seat++) {
            packed = KitchenRules.withBites(packed, seat, seat + 1);
        }
        packed = KitchenRules.withBites(packed, 2, 0);
        assertArrayEquals(new int[] {1, 2, 0, 4}, new int[] {KitchenRules.bites(packed, 0), KitchenRules.bites(packed, 1), KitchenRules.bites(packed, 2), KitchenRules.bites(packed, 3)});
    }

    /** Lentils want a spoon, menemen wants bread and nobody takes a fork to a simit. */
    @Test
    void theCutleryFits() {
        Map<Dish, Serving> wanted = new java.util.EnumMap<>(Map.of(Dish.LENTIL_SOUP, Serving.SPOON, Dish.MENEMEN, Serving.BREAD, Dish.MANTI, Serving.FORK, Dish.BULGUR_PILAF, Serving.SPOON,
                Dish.STUFFED_PEPPERS, Serving.FORK, Dish.LAHMACUN, Serving.HAND, Dish.SIMIT, Serving.HAND, Dish.KUNEFE, Serving.FORK,
                Dish.TURKISH_TEA, Serving.GLASS, Dish.TURKISH_COFFEE, Serving.CUP));
        wanted.put(Dish.AYRAN, Serving.COPPER);
        wanted.forEach((dish, serving) -> assertEquals(serving, Serving.of(dish.path, dish.style), dish.path));
        assertEquals(Serving.FORK, Serving.of(Dish.BAKLAVA.path, Dish.BAKLAVA.style));
    }
}
