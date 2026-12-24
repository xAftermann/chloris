/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Tests of the tables everything is registered from and of both settings files as a whole.
 * In: Flora, WildFlora, Crop, Dish, Insect, Comfort and ChlorisConfig. Out: failed tests for double names, missing plants and lost settings.
 * INVARIANT: numbers the design asks for stand here a second time, a change of a list has to be meant.
 * INVARIANT: goes through every setting, a new one is tested without a new line here.
 */
package woldan.chloris.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class FloraRegistryAndConfigTest {
    @TempDir
    Path folder;

    /** The settings are static, the other tests want the usual ones. */
    @AfterEach
    void usual() throws IOException {
        for (ConfigFile file : List.of(ChlorisConfig.COMMON, ChlorisConfig.CLIENT)) {
            Files.deleteIfExists(folder.resolve(file.fileName()));
            assertEquals(ConfigFile.Result.CREATED, file.load(folder));
        }
    }

    @Test
    void listIsCompleteAndUnique() {
        assertEquals(56, Flora.values().length);
        Set<String> paths = Arrays.stream(Flora.values()).map(f -> f.path).collect(Collectors.toSet());
        assertEquals(56, paths.size());
        assertTrue(paths.stream().allMatch(p -> p.matches("[a-z_]+")));
        assertEquals(4, Arrays.stream(Flora.values()).filter(Flora::hybrid).count());
        assertTrue(Arrays.stream(Flora.values()).allMatch(f -> f.light >= 0 && f.light <= 15));
    }

    @Test
    void everyPlantButHybridsGrowsSomewhere() {
        Set<Flora> wild = EnumSet.noneOf(Flora.class);
        Set<WildFlora.Habitat> habitats = EnumSet.noneOf(WildFlora.Habitat.class);
        for (WildFlora.Wild entry : WildFlora.ALL) {
            if (entry.plant() instanceof Flora flora) {
                wild.add(flora);
            }
            habitats.add(entry.habitat());
            assertTrue(entry.spread() > 0 && entry.spread() < 8, entry.toString());
            assertTrue(entry.tries() > 0 && entry.perChunk() > 0, entry.toString());
        }
        for (Flora flora : Flora.values()) {
            assertEquals(!flora.hybrid(), wild.contains(flora), flora.path);
        }
        assertEquals(WildFlora.Habitat.values().length, habitats.size());
    }

    @Test
    void patchesFollowChance() {
        var lantern = new WildFlora.Wild(Flora.AMBER_LANTERN, WildFlora.Habitat.LUSH_CAVES, WildFlora.Group.EXOTIC, 2.25, 1, 1, WildFlora.Place.CEILING);
        assertEquals(3, lantern.patches(0.2));
        assertEquals(2, lantern.patches(0.3));
    }

    /** Two things with one name would stop the game when it starts. */
    @Test
    void noNameIsTakenTwice() {
        List<String> blocks = new ArrayList<>();
        List<String> items = new ArrayList<>();
        for (Flora flora : Flora.values()) {
            blocks.add(flora.path);
            items.add(flora.path);
            if (flora.potted()) {
                blocks.add("potted_" + flora.path);
            }
        }
        for (Crop crop : Crop.values()) {
            blocks.add(crop.block);
            items.add(crop.fruit);
            if (!crop.sowsItself()) {
                items.add(crop.seed);
            }
        }
        Arrays.stream(Dish.values()).forEach(dish -> items.add(dish.path));
        Arrays.stream(Insect.values()).forEach(insect -> items.add(insect.path));
        assertEquals(blocks.size(), new HashSet<>(blocks).size());
        assertEquals(items.size(), new HashSet<>(items).size());
        // A crop and its fruit are two things, the game would take one for the item of the other
        assertTrue(Arrays.stream(Crop.values()).noneMatch(crop -> items.contains(crop.block)));
        assertTrue(items.stream().allMatch(path -> path.matches("[a-z][a-z_]*[a-z]")));
        assertTrue(Arrays.stream(Flora.values()).filter(Flora::potted).count() >= 45);
    }

    @Test
    void theKitchenIsAsBigAsPromised() {
        assertEquals(43, Arrays.stream(Dish.values()).filter(dish -> !dish.petals()).count());
        assertEquals(18, Crop.values().length);
        for (Dish dish : Dish.values()) {
            assertSame(dish, Dish.of(dish.path));
            assertTrue(dish.nutrition > 0 && dish.saturation > 0.0F, dish.path);
            assertTrue(!dish.drink() || dish.vessel != Dish.Vessel.NONE, dish.path + " is drunk from nothing");
        }
        for (Crop crop : Crop.values()) {
            assertSame(crop, Crop.of(crop.fruit));
            assertTrue(crop.picked() < Crop.OLDEST && crop.patience(true) <= crop.patience(false), crop.block);
        }
        assertEquals(EnumSet.allOf(BiteStyle.class), Arrays.stream(Dish.values()).map(dish -> dish.style).collect(Collectors.toCollection(() -> EnumSet.noneOf(BiteStyle.class))));
        // Only a shared meal gives the blessing of the table
        assertEquals(EnumSet.complementOf(EnumSet.of(Comfort.SHARED_TABLE)), Arrays.stream(Dish.values()).map(dish -> dish.comfort).filter(c -> c != null)
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(Comfort.class))));
    }

    private JsonObject read(ConfigFile file) throws IOException {
        return JsonParser.parseString(Files.readString(folder.resolve(file.fileName()))).getAsJsonObject();
    }

    /** Changes every single setting, loads the file and saves it again: nothing may be lost or bent. */
    @Test
    void everySettingSurvivesTheRoundTrip() throws IOException {
        int count = 0;
        for (ConfigFile file : List.of(ChlorisConfig.COMMON, ChlorisConfig.CLIENT)) {
            file.load(folder);
            JsonObject changed = read(file);
            for (Map.Entry<String, JsonElement> group : changed.entrySet()) {
                if (!group.getValue().isJsonObject()) {
                    continue;
                }
                for (Map.Entry<String, JsonElement> entry : group.getValue().getAsJsonObject().entrySet()) {
                    JsonPrimitive old = entry.getValue().getAsJsonPrimitive();
                    // Halfway to zero stays in the range for almost all of them, the others are clamped and then stay
                    entry.setValue(old.isBoolean() ? new JsonPrimitive(!old.getAsBoolean()) : new JsonPrimitive(Math.ceil(old.getAsDouble() * 5) / 10));
                    count++;
                }
            }
            Files.writeString(folder.resolve(file.fileName()), changed.toString());
            file.load(folder);
            assertTrue(file.save(folder));
            JsonObject first = read(file);
            assertEquals(ConfigFile.Result.READ, file.load(folder));
            assertTrue(file.save(folder));
            assertEquals(first, read(file));
            for (Map.Entry<String, JsonElement> group : changed.entrySet()) {
                if (group.getValue().isJsonObject()) {
                    group.getValue().getAsJsonObject().entrySet().stream().filter(e -> e.getValue().getAsJsonPrimitive().isBoolean())
                            .forEach(e -> assertEquals(e.getValue(), first.getAsJsonObject(group.getKey()).get(e.getKey()), e.getKey()));
                }
            }
        }
        assertTrue(count > 30, "only " + count + " settings");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "{\"eating\": {\"enabled\": fal", "[1, 2]", "\u0000"})
    void bothFilesRecoverFromDamage(String text) throws IOException {
        for (ConfigFile file : List.of(ChlorisConfig.COMMON, ChlorisConfig.CLIENT)) {
            file.load(folder);
            JsonObject whole = read(file);
            Files.writeString(folder.resolve(file.fileName()), text);
            assertEquals(ConfigFile.Result.REPAIRED, file.load(folder));
            assertEquals(whole, read(file));
            assertEquals(text, Files.readString(folder.resolve(file.fileName().replace(".json", ".broken.json"))));
        }
    }

    /** Every way of eating has its own switch, and the big one stops them all. */
    @Test
    void everyWayOfEatingCanBeSwitchedOff() throws IOException {
        for (BiteStyle style : BiteStyle.values()) {
            ChlorisConfig.CLIENT.load(folder);
            assertTrue(ChlorisConfig.Eating.on(style));
            JsonObject json = read(ChlorisConfig.CLIENT);
            JsonObject eating = json.getAsJsonObject("eating");
            String key = eating.keySet().stream().filter(k -> k.replace("_", "").equalsIgnoreCase(style.name().replace("_", ""))).findFirst().orElse(null);
            assertNotNull(key, style.name());
            eating.addProperty(key, false);
            Files.writeString(folder.resolve(ChlorisConfig.CLIENT.fileName()), json.toString());
            ChlorisConfig.CLIENT.load(folder);
            for (BiteStyle other : BiteStyle.values()) {
                assertEquals(other != style, ChlorisConfig.Eating.on(other), style + " switches " + other);
            }
            ChlorisConfig.Eating.ENABLED.set(false);
            assertFalse(ChlorisConfig.Eating.on(style));
            Files.delete(folder.resolve(ChlorisConfig.CLIENT.fileName()));
        }
    }
}
