/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Asks Modrinth, and GitHub when Modrinth does not answer, whether a newer Chloris is out for this loader and game.
 * In: the version tools/buildmod.py wrote into the jar. Out: one Update, or nothing.
 * INVARIANT: runs on a thread of its own, a question is given up after three seconds and an error is only silence.
 * INVARIANT: the links are fixed, nothing from an answer ends up in one, and nothing is downloaded.
 * INVARIANT: sends no name, no id and no version, only which loader and game version the list should be for.
 */
package woldan.chloris.core;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ChlorisUpdateChecker {
    public static final int TIMEOUT_MS = 3000;
    static final String MODRINTH_PAGE = "https://modrinth.com/mod/chloris";
    static final String GITHUB_PAGE = "https://github.com/xAftermann/chloris/releases/latest";
    private static final String MODRINTH = "https://api.modrinth.com/v2/project/chloris/version";
    private static final String GITHUB = "https://api.github.com/repos/xAftermann/chloris/releases/latest";
    private static final int MOST_BYTES = 2 << 20;
    private static final Pattern VERSION = Pattern.compile("v?(\\d{1,6})\\.(\\d{1,6})\\.(\\d{1,6})(?:-([0-9A-Za-z.]{1,32}))?");
    private static final Pattern OWN = Pattern.compile("([^+]+)\\+((fabric|quilt|forge|neoforge)-([0-9.]+))(?:-[0-9.]+)?");

    /** A newer version and the page that has it. */
    public record Update(String version, String link) {
    }

    /** Reads the text behind an address, the test puts its own answers here. */
    interface Web {
        String get(String address) throws IOException;
    }

    private static volatile Update found;
    private static volatile boolean ready;

    private ChlorisUpdateChecker() {
    }

    /** Looks for an update in the background, the game never waits for it. */
    public static void start() {
        daemon("Chloris update check", () -> {
            try {
                found = look(address -> limited(ChlorisUpdateChecker::read, address, TIMEOUT_MS), ownVersion());
            } catch (RuntimeException e) {
                // No news then, an update check is never worth an error
                found = null;
            }
            ready = true;
        });
    }

    /** Whether the answer is there, whatever it is. */
    public static boolean ready() {
        return ready;
    }

    /** The newer version, null when there is none or nobody answered. */
    public static Update found() {
        return found;
    }

    /** own is like 1.3.0+fabric-1.21-1.21.1. Null for no news. */
    static Update look(Web web, String own) {
        Matcher mine = OWN.matcher(own == null ? "" : own);
        if (!mine.matches()) {
            return null;
        }
        String newest;
        String link = MODRINTH_PAGE;
        try {
            newest = modrinth(web.get(MODRINTH + "?include_changelog=false&loaders=" + list(mine.group(3))
                    + "&game_versions=" + list(mine.group(4))), mine.group(2));
        } catch (IOException | RuntimeException e) {
            link = GITHUB_PAGE;
            try {
                newest = github(web.get(GITHUB), mine.group(2));
            } catch (IOException | RuntimeException again) {
                return null;
            }
        }
        return newest != null && compare(newest, mine.group(1)) > 0 ? new Update(newest, link) : null;
    }

    /** The newest full release in an answer of Modrinth, null when there is none. */
    static String modrinth(String json, String target) {
        String best = null;
        for (JsonElement entry : new Gson().fromJson(json, JsonArray.class)) {
            JsonObject version = entry.getAsJsonObject();
            String number = version.get("version_number").getAsString();
            int plus = number.indexOf('+');
            if (plus < 0 || !"release".equals(version.get("version_type").getAsString()) || !fits(number.substring(plus + 1), target)) {
                continue;
            }
            String plain = number.substring(0, plus);
            if (VERSION.matcher(plain).matches() && (best == null || compare(plain, best) > 0)) {
                best = plain;
            }
        }
        return best;
    }

    /** The version of the latest release on GitHub, null when it has no jar for this loader and game version. */
    static String github(String json, String target) {
        JsonObject release = new Gson().fromJson(json, JsonObject.class);
        String tag = release.get("tag_name").getAsString();
        if (!VERSION.matcher(tag).matches()) {
            return null;
        }
        for (JsonElement asset : release.getAsJsonArray("assets")) {
            String name = asset.getAsJsonObject().get("name").getAsString();
            int plus = name.indexOf('+');
            if (plus >= 0 && name.endsWith(".jar") && fits(name.substring(plus + 1, name.length() - 4), target)) {
                return tag.startsWith("v") ? tag.substring(1) : tag;
            }
        }
        return null;
    }

    // fabric-1.21-1.21.1 fits fabric-1.21, fabric-1.21.11 does not
    private static boolean fits(String text, String target) {
        return text.equals(target) || text.startsWith(target + "-");
    }

    /** Below zero when a is older than b, by the rules of semantic versioning. A text that is no version is the oldest. */
    static int compare(String a, String b) {
        Matcher x = VERSION.matcher(a);
        Matcher y = VERSION.matcher(b);
        boolean first = x.matches();
        boolean second = y.matches();
        if (!first || !second) {
            return Boolean.compare(first, second);
        }
        for (int i = 1; i <= 3; i++) {
            int order = Integer.compare(Integer.parseInt(x.group(i)), Integer.parseInt(y.group(i)));
            if (order != 0) {
                return order;
            }
        }
        if (x.group(4) == null || y.group(4) == null) {
            return Boolean.compare(x.group(4) == null, y.group(4) == null);
        }
        String[] left = x.group(4).split("\\.");
        String[] right = y.group(4).split("\\.");
        for (int i = 0; i < Math.min(left.length, right.length); i++) {
            boolean number = left[i].matches("\\d{1,9}");
            boolean other = right[i].matches("\\d{1,9}");
            int order = number && other ? Integer.compare(Integer.parseInt(left[i]), Integer.parseInt(right[i]))
                    : number != other ? Boolean.compare(other, number) : left[i].compareTo(right[i]);
            if (order != 0) {
                return order;
            }
        }
        return Integer.compare(left.length, right.length);
    }

    private static String list(String entry) {
        return URLEncoder.encode("[\"" + entry + "\"]", StandardCharsets.UTF_8);
    }

    /** The version tools/buildmod.py wrote into this jar, null when there is none. */
    static String ownVersion() {
        try (InputStream in = ChlorisUpdateChecker.class.getResourceAsStream("/chloris.properties")) {
            if (in == null) {
                return null;
            }
            Properties text = new Properties();
            text.load(in);
            return text.getProperty("version");
        } catch (IOException | IllegalArgumentException e) {
            return null;
        }
    }

    /** Waits for an answer only so long. A name server that hangs ignores the limits of the connection itself. */
    static String limited(Web web, String address, int millis) throws IOException {
        FutureTask<String> question = new FutureTask<>(() -> web.get(address));
        daemon("Chloris update question", question);
        try {
            return question.get(millis, TimeUnit.MILLISECONDS);
        } catch (TimeoutException | ExecutionException e) {
            question.cancel(true);
            throw new IOException("No answer", e);
        } catch (InterruptedException e) {
            question.cancel(true);
            Thread.currentThread().interrupt();
            throw new IOException("Stopped", e);
        }
    }

    private static void daemon(String name, Runnable work) {
        Thread thread = new Thread(work, name);
        thread.setDaemon(true);
        thread.setPriority(Thread.MIN_PRIORITY);
        thread.start();
    }

    private static String read(String address) throws IOException {
        HttpURLConnection line = (HttpURLConnection) URI.create(address).toURL().openConnection();
        try {
            line.setConnectTimeout(TIMEOUT_MS);
            line.setReadTimeout(TIMEOUT_MS);
            line.setUseCaches(false);
            line.setInstanceFollowRedirects(false);
            line.setRequestProperty("User-Agent", "chloris update check");
            line.setRequestProperty("Accept", "application/json");
            if (line.getResponseCode() != 200) {
                throw new IOException("Answer " + line.getResponseCode());
            }
            ByteArrayOutputStream text = new ByteArrayOutputStream();
            try (InputStream in = line.getInputStream()) {
                byte[] part = new byte[8192];
                for (int n = in.read(part); n >= 0; n = in.read(part)) {
                    text.write(part, 0, n);
                    if (text.size() > MOST_BYTES || Thread.currentThread().isInterrupted()) {
                        throw new IOException("Too long");
                    }
                }
            }
            return text.toString(StandardCharsets.UTF_8);
        } finally {
            line.disconnect();
        }
    }
}
