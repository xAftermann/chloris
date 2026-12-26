/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Tests of ConfigFile and ChlorisConfig with real files in a temporary folder.
 * INVARIANT: every test loads both files anew, the entries are static and would carry values over otherwise.
 */
package woldan.chloris.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ChlorisConfigTest {
    @TempDir
    Path folder;

    @BeforeEach
    void fresh() {
        assertEquals(ConfigFile.Result.CREATED, ChlorisConfig.COMMON.load(folder));
        assertEquals(ConfigFile.Result.CREATED, ChlorisConfig.CLIENT.load(folder));
    }

    private Path common() {
        return folder.resolve("chloris_common.json");
    }

    private JsonObject read() throws IOException {
        return JsonParser.parseString(Files.readString(common())).getAsJsonObject();
    }

    @Test
    void everyGroupIsInItsFile() throws IOException {
        assertTrue(read().keySet().containsAll(java.util.Set.of("worldgen", "worms", "carnivorous", "breeding", "insects", "table")));
        JsonObject client = JsonParser.parseString(Files.readString(folder.resolve("chloris_client.json"))).getAsJsonObject();
        assertTrue(client.keySet().containsAll(java.util.Set.of("eating", "ambience", "guide", "updates")));
        assertFalse(client.has("worms"));
    }

    @Test
    void valuesSurviveSavingAndLoading() {
        ChlorisConfig.Worms.GROWTH.set(2.75);
        ChlorisConfig.Worms.RAIN.set(false);
        ChlorisConfig.Insects.PER_PLAYER.set(3);
        assertTrue(ChlorisConfig.COMMON.save(folder));
        ChlorisConfig.Worms.GROWTH.set(2.0);
        ChlorisConfig.Worms.RAIN.set(true);
        assertEquals(ConfigFile.Result.READ, ChlorisConfig.COMMON.load(folder));
        assertEquals(2.75, ChlorisConfig.Worms.GROWTH.get());
        assertFalse(ChlorisConfig.Worms.RAIN.get());
        assertEquals(3, ChlorisConfig.Insects.PER_PLAYER.asInt());
        assertFalse(Files.exists(folder.resolve("chloris_common.new.json")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "{", "[]", "null", "42", "{\"worms\": {\"enabled\": tr", "\u0000\u0001"})
    void aBrokenFileIsKeptAndReplaced(String text) throws IOException {
        Files.writeString(common(), text);
        assertEquals(ConfigFile.Result.REPAIRED, ChlorisConfig.COMMON.load(folder));
        assertEquals(text, Files.readString(folder.resolve("chloris_common.broken.json")));
        assertEquals(2.5, ChlorisConfig.Worms.GROWTH.get());
        assertEquals(ConfigFile.Result.READ, ChlorisConfig.COMMON.load(folder));
    }

    @Test
    void oneStrangeValueDoesNotTouchTheOthers() throws IOException {
        Files.writeString(common(), "{\"worms\": {\"growthMultiplier\": \"fast\", \"minutesPerWorm\": 7, \"enabled\": 1},"
                + " \"insects\": 5, \"breeding\": {\"hybridChance\": 1e999}}");
        assertEquals(ConfigFile.Result.COMPLETED, ChlorisConfig.COMMON.load(folder));
        assertEquals(2.5, ChlorisConfig.Worms.GROWTH.get());
        assertEquals(7, ChlorisConfig.Worms.MINUTES.asInt());
        assertTrue(ChlorisConfig.Worms.ENABLED.get());
        assertEquals(0.05, ChlorisConfig.Breeding.HYBRID.get());
        assertEquals(10, ChlorisConfig.Insects.PER_PLAYER.asInt());
        assertEquals(ConfigFile.Result.READ, ChlorisConfig.COMMON.load(folder));
    }

    @Test
    void numbersStayInTheirRange() throws IOException {
        Files.writeString(common(), "{\"worms\": {\"growthMultiplier\": 900, \"tillingChance\": -4, \"minutesPerWorm\": 7.6}}");
        ChlorisConfig.COMMON.load(folder);
        assertEquals(3.0, ChlorisConfig.Worms.GROWTH.get());
        assertEquals(0.0, ChlorisConfig.Worms.TILLING.get());
        assertEquals(8, ChlorisConfig.Worms.MINUTES.asInt());
        ChlorisConfig.Worms.GROWTH.set(Double.NaN);
        assertEquals(2.5, ChlorisConfig.Worms.GROWTH.get());
    }

    @Test
    void unknownEntriesStay() throws IOException {
        Files.writeString(common(), "{\"later\": {\"a\": 1}, \"worms\": {\"song\": \"wriggle\"}}");
        ChlorisConfig.COMMON.load(folder);
        assertEquals(1, read().getAsJsonObject("later").get("a").getAsInt());
        assertEquals("wriggle", read().getAsJsonObject("worms").get("song").getAsString());
    }

    @Test
    void dependentNumbersKeepTheirOrder() {
        assertEquals(1200, ChlorisConfig.digestTicks(0.0));
        assertEquals(1800, ChlorisConfig.digestTicks(1.0));
        ChlorisConfig.Carnivorous.DIGEST_FROM.set(100);
        assertEquals(2000, ChlorisConfig.digestTicks(0.0));
        assertEquals(2000, ChlorisConfig.digestTicks(5.0));
        ChlorisConfig.Worms.MINUTES.set(200);
        assertEquals(200 * 1200, ChlorisConfig.fertileTicks());
    }

    @Test
    void slidersKeepRoundValues() {
        for (ConfigFile file : new ConfigFile[] {ChlorisConfig.COMMON, ChlorisConfig.CLIENT}) {
            for (String group : file.groups()) {
                file.group(group).forEach((name, entry) -> {
                    if (entry instanceof ConfigFile.Number number) {
                        double usual = number.get();
                        Dial.turn(number, Dial.place(number));
                        assertEquals(usual, number.get(), group + "." + name);
                        Dial.turn(number, 0.0);
                        assertEquals(number.low(), number.get(), name);
                        Dial.turn(number, 1.0);
                        assertEquals(number.high(), number.get(), name);
                        entry.reset();
                        assertEquals(usual, number.get(), name);
                    }
                });
            }
        }
        assertEquals("15", Dial.text(ChlorisConfig.Worms.BONUS_YIELD));
        assertEquals("2.5", Dial.text(ChlorisConfig.Worms.GROWTH));
        assertEquals("60", Dial.text(ChlorisConfig.Carnivorous.DIGEST_FROM));
        assertFalse(Dial.percent(ChlorisConfig.Worldgen.MEADOW));
    }

    @Test
    void particlesFollowTheirSetting() {
        assertEquals(1, ChlorisConfig.Ambience.grains(0.99));
        ChlorisConfig.Ambience.PARTICLES.set(0.0);
        assertEquals(0, ChlorisConfig.Ambience.grains(0.0));
        ChlorisConfig.Ambience.PARTICLES.set(1.5);
        assertEquals(2, ChlorisConfig.Ambience.grains(0.2));
        assertEquals(1, ChlorisConfig.Ambience.grains(0.7));
    }

    @Test
    void namesAreCheckedWhenTheyAreAdded() {
        ConfigFile file = new ConfigFile("test");
        file.flag("a.b", true);
        assertThrows(IllegalArgumentException.class, () -> file.flag("a.b", false));
        assertThrows(IllegalArgumentException.class, () -> file.flag("plain", false));
        assertThrows(IllegalArgumentException.class, () -> file.number("a.c", 5.0, 0.0, 1.0));
    }
}
