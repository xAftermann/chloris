/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Tests of Guide: every plant has a place or parents, every state of a block has the right step.
 * INVARIANT: whether the keys have a text is looked at by tools/validate_chloris_assets.py.
 */
package woldan.chloris.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class GuideTest {
    private static List<String> keys(String path) {
        return Guide.about(path).stream().map(Guide.Line::key).toList();
    }

    @Test
    void everyPlantTellsWhereItComesFrom() {
        for (Flora flora : Flora.values()) {
            assertTrue(keys(flora.path).contains(flora.hybrid() ? "guide.chloris.hybrid" : "guide.chloris.wild"), flora.path);
        }
        for (Crop crop : Crop.values()) {
            assertTrue(keys(crop.seed).contains("guide.chloris.wild"), crop.seed);
            assertTrue(keys(crop.seed).stream().anyMatch(key -> key.startsWith("guide.chloris.sow.")), crop.seed);
        }
    }

    @Test
    void parentsAndChildrenNameEachOther() {
        Guide.Line rose = Guide.about("royal_indigo_rose").get(0);
        assertEquals(List.of("block.chloris.black_rose", "block.chloris.bluebell"), rose.parts());
        Guide.Line bell = Guide.about("bluebell").get(0);
        assertEquals("guide.chloris.parent", bell.key());
        assertEquals(List.of("block.chloris.black_rose", "block.chloris.royal_indigo_rose"), bell.parts());
        assertNull(Pollination.family(Flora.LAVENDER));
    }

    @Test
    void dishesTellTheirEffect() {
        Guide.Line soup = Guide.about("lentil_soup").get(0);
        assertEquals("potion.withDuration", soup.key());
        assertEquals(List.of("effect.chloris.warming_comfort", "3:00"), soup.parts());
        assertEquals("0:15", Guide.about("baklava").get(0).parts().get(1));
        assertTrue(Guide.about("simit").isEmpty());
        assertEquals(List.of("guide.chloris.raw"), keys("raw_simit"));
        assertEquals(List.of("guide.chloris.insect"), keys("luna_moth"));
        assertTrue(Guide.about("nothing_of_ours").isEmpty());
    }

    @Test
    void theSamovarLeadsFromStepToStep() {
        List<String> steps = List.of("water", "coal", "leaves", "wait", "pour");
        for (int fill = 0; fill <= KitchenRules.SAMOVAR_LAST; fill++) {
            assertEquals("guide.chloris.step.samovar." + steps.get(Math.min(fill, 4)), Guide.samovar(fill).key());
        }
        assertEquals(List.of("6"), Guide.samovar(KitchenRules.SAMOVAR_FULL).parts());
        assertEquals(List.of("1"), Guide.samovar(KitchenRules.SAMOVAR_LAST).parts());
    }

    @Test
    void cezveAndOvenKnowWhatIsMissing() {
        assertEquals("guide.chloris.step.cezve.cold", Guide.cezve(KitchenRules.CEZVE_COFFEE, false).key());
        assertEquals("guide.chloris.step.cezve.wait", Guide.cezve(KitchenRules.CEZVE_COFFEE, true).key());
        assertEquals(List.of("2"), Guide.cezve(KitchenRules.CEZVE_FOAM, false).parts());
        assertEquals("guide.chloris.step.oven.light", Guide.oven(false, true, false).key());
        assertEquals("guide.chloris.step.oven.fill", Guide.oven(true, false, false).key());
        assertEquals("guide.chloris.step.oven.wait", Guide.oven(true, true, false).key());
        assertEquals("guide.chloris.step.oven.take", Guide.oven(true, true, true).key());
    }

    @Test
    void plantsOnlySpeakUpWhenThereIsSomething() {
        assertNull(Guide.plant(Flora.VENUS_FLYTRAP, 0));
        assertNull(Guide.plant(Flora.SUNDEW, 2));
        assertNull(Guide.plant(Flora.LAVENDER, 1));
        assertNull(Guide.plant(Flora.GIANT_SNAP_BLOOM, PlantRules.FULL));
        assertEquals(List.of("3"), Guide.plant(Flora.GIANT_SNAP_BLOOM, 0).parts());
        assertEquals("guide.chloris.step.snapbloom.take", Guide.plant(Flora.GIANT_SNAP_BLOOM, PlantRules.FULL + 1).key());
        assertFalse(Guide.plant(Flora.PITCHER_PLANT, PlantRules.FULL).list());
    }
}
