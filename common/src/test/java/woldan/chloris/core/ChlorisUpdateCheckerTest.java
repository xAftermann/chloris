/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Tests of ChlorisUpdateChecker with made up answers.
 * INVARIANT: no test touches the network, every answer is written here.
 */
package woldan.chloris.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ChlorisUpdateCheckerTest {
    private static final String OWN = "1.3.0+fabric-1.21-1.21.1";

    private static String entry(String number, String type) {
        return "{\"version_number\":\"" + number + "\",\"version_type\":\"" + type + "\"}";
    }

    private static String release(String tag, String jar) {
        return "{\"tag_name\":\"" + tag + "\",\"assets\":[{\"name\":\"SHA256SUMS.txt\"},{\"name\":\"" + jar + "\"}]}";
    }

    @Test
    void versionsHaveAnOrder() {
        String[] rising = {"nonsense", "0.9.9", "1.0.0-alpha", "1.0.0-alpha.1", "1.0.0-beta.2", "1.0.0-beta.11", "1.0.0", "1.0.10", "1.2.0", "v2.0.0"};
        for (int i = 0; i < rising.length; i++) {
            for (int k = 0; k < rising.length; k++) {
                assertEquals(Integer.signum(i - k), Integer.signum(ChlorisUpdateChecker.compare(rising[i], rising[k])), rising[i] + " and " + rising[k]);
            }
        }
    }

    @Test
    void onlyFullReleasesForTheOwnJarCount() {
        String json = "[" + String.join(",", entry("1.9.0+fabric-1.21.11", "release"), entry("1.8.0+forge-1.21-1.21.1", "release"),
                entry("1.7.0+quilt-1.21-1.21.1", "release"), entry("1.5.0-beta.1+fabric-1.21-1.21.1", "beta"),
                entry("1.4.0+fabric-1.21-1.21.1", "release"), entry("1.3.1+fabric-1.21-1.21.1", "release"),
                entry("strange+fabric-1.21", "release"), entry("7.0.0", "release")) + "]";
        assertEquals("1.4.0", ChlorisUpdateChecker.modrinth(json, "fabric-1.21"));
        assertEquals("1.7.0", ChlorisUpdateChecker.modrinth(json, "quilt-1.21"));
        assertNull(ChlorisUpdateChecker.modrinth("[]", "fabric-1.21"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"fabric", "quilt", "forge", "neoforge"})
    void modrinthIsAskedFirstForEveryLoader(String loader) {
        List<String> asked = new ArrayList<>();
        ChlorisUpdateChecker.Update update = ChlorisUpdateChecker.look(address -> {
            asked.add(address);
            return "[" + entry("1.4.0+" + loader + "-1.21-1.21.1", "release") + "]";
        }, "1.3.0+" + loader + "-1.21-1.21.1");
        assertEquals(List.of("https://api.modrinth.com/v2/project/chloris/version?include_changelog=false&loaders=%5B%22" + loader
                + "%22%5D&game_versions=%5B%221.21%22%5D"), asked);
        assertEquals(new ChlorisUpdateChecker.Update("1.4.0", "https://modrinth.com/mod/chloris"), update);
    }

    @Test
    void theSameOrAnOlderVersionIsNoNews() {
        for (String number : new String[] {"1.3.0", "1.2.9", "0.1.0"}) {
            assertNull(ChlorisUpdateChecker.look(address -> "[" + entry(number + "+fabric-1.21-1.21.1", "release") + "]", OWN), number);
        }
    }

    @Test
    void githubAnswersWhenModrinthDoesNot() {
        ChlorisUpdateChecker.Web web = address -> {
            if (address.contains("modrinth")) {
                throw new IOException("Answer 404");
            }
            return release("v1.4.0", "Chloris-1.4.0+fabric-1.21-1.21.1.jar");
        };
        assertEquals(new ChlorisUpdateChecker.Update("1.4.0", "https://github.com/xAftermann/chloris/releases/latest"), ChlorisUpdateChecker.look(web, OWN));
        assertNull(ChlorisUpdateChecker.look(web, "1.3.0+forge-1.21-1.21.1"));
        assertNull(ChlorisUpdateChecker.github(release("v1.4.0", "Chloris-1.4.0+fabric-1.21.11.jar"), "fabric-1.21"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "<html>", "{}", "[1]", "[{}]", "null", "{\"tag_name\":5,\"assets\":{}}"})
    void aStrangeAnswerIsSilence(String broken) {
        assertNull(ChlorisUpdateChecker.look(address -> broken, OWN));
    }

    @Test
    void withoutAVersionNothingIsAsked() {
        for (String own : new String[] {null, "", "1.0.0", "1.0.0+rift-1.13"}) {
            assertNull(ChlorisUpdateChecker.look(address -> {
                throw new AssertionError(address);
            }, own));
        }
    }

    /** A connection that hangs, and even one that ignores its interruption, is left alone when its time is up. */
    @Test
    void aHangingQuestionIsGivenUp() {
        assertEquals(3000, ChlorisUpdateChecker.TIMEOUT_MS);
        long begun = System.nanoTime();
        assertThrows(IOException.class, () -> ChlorisUpdateChecker.limited(address -> {
            long end = System.nanoTime() + 5_000_000_000L;
            while (System.nanoTime() < end) {
                Thread.onSpinWait();
            }
            return "[]";
        }, "x", 150));
        long took = (System.nanoTime() - begun) / 1_000_000L;
        assertTrue(took >= 140 && took < 2500, took + " ms");
    }

    @Test
    void anAnswerInTimeAndAnErrorComeThrough() throws IOException {
        assertEquals("yes x", ChlorisUpdateChecker.limited(address -> "yes " + address, "x", 2000));
        assertThrows(IOException.class, () -> ChlorisUpdateChecker.limited(address -> {
            throw new IllegalStateException();
        }, "x", 2000));
    }
}
