/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * One JSON config file with typed entries that always hold a usable value.
 * In: entries, each with a dotted name, a usual value and a range, then a folder. Out: values, and a complete file on disk.
 * INVARIANT: load never throws. A missing, strange or endless value falls back to its usual value alone.
 * INVARIANT: a file that is no JSON object is kept as <name>.broken.json before a fresh one takes its place.
 * INVARIANT: entries this version does not know stay in the file, so going back and forth between versions loses nothing.
 * INVARIANT: the file is written aside and then moved, a crash in between leaves the old one whole.
 */
package woldan.chloris.core;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ConfigFile {
    /** What happened to the file, for one line in the log. */
    public enum Result {
        READ, CREATED, COMPLETED, REPAIRED, UNWRITABLE
    }

    private final String name;
    private final Map<String, Entry> entries = new LinkedHashMap<>();
    private JsonObject content = new JsonObject();

    public ConfigFile(String name) {
        this.name = name;
    }

    public String fileName() {
        return name + ".json";
    }

    public abstract static class Entry {
        private Entry() {
        }

        abstract JsonPrimitive write();

        /** Takes over a value, false when it was not usable as it stood. */
        abstract boolean read(JsonPrimitive json);

        /** Back to the usual value. */
        public abstract void reset();
    }

    public static final class Flag extends Entry {
        private final boolean usual;
        private volatile boolean value;

        private Flag(boolean usual) {
            this.usual = usual;
            this.value = usual;
        }

        public boolean get() {
            return value;
        }

        public void set(boolean value) {
            this.value = value;
        }

        @Override
        JsonPrimitive write() {
            return new JsonPrimitive(value);
        }

        @Override
        boolean read(JsonPrimitive json) {
            if (!json.isBoolean()) {
                return false;
            }
            value = json.getAsBoolean();
            return true;
        }

        @Override
        public void reset() {
            value = usual;
        }
    }

    public static final class Number extends Entry {
        private final double usual;
        private final double low;
        private final double high;
        private final boolean whole;
        private volatile double value;

        private Number(double usual, double low, double high, boolean whole) {
            if (!(low <= usual && usual <= high)) {
                throw new IllegalArgumentException(usual + " is not between " + low + " and " + high);
            }
            this.usual = usual;
            this.low = low;
            this.high = high;
            this.whole = whole;
            this.value = usual;
        }

        public double get() {
            return value;
        }

        public int asInt() {
            return (int) Math.round(value);
        }

        public double low() {
            return low;
        }

        public double high() {
            return high;
        }

        public boolean whole() {
            return whole;
        }

        /** Clamps into the range, NaN and endless values become the usual one. */
        public void set(double wanted) {
            double next = Double.isFinite(wanted) ? Math.min(high, Math.max(low, wanted)) : usual;
            value = whole ? Math.rint(next) : next;
        }

        @Override
        JsonPrimitive write() {
            return whole ? new JsonPrimitive((long) value) : new JsonPrimitive(BigDecimal.valueOf(value));
        }

        @Override
        boolean read(JsonPrimitive json) {
            if (!json.isNumber()) {
                return false;
            }
            double wanted;
            try {
                wanted = json.getAsDouble();
            } catch (NumberFormatException e) {
                return false;
            }
            set(wanted);
            return value == wanted;
        }

        @Override
        public void reset() {
            value = usual;
        }
    }

    /** The entries of a group by their name, in the order of the file. */
    public Map<String, Entry> group(String group) {
        Map<String, Entry> found = new LinkedHashMap<>();
        entries.forEach((path, entry) -> {
            if (path.startsWith(group + ".")) {
                found.put(path.substring(group.length() + 1), entry);
            }
        });
        return found;
    }

    /** The names of all groups, in the order of the file. */
    public List<String> groups() {
        return entries.keySet().stream().map(path -> path.substring(0, path.indexOf('.'))).distinct().toList();
    }

    public Flag flag(String path, boolean usual) {
        return add(path, new Flag(usual));
    }

    public Number number(String path, double usual, double low, double high) {
        return add(path, new Number(usual, low, high, false));
    }

    public Number whole(String path, int usual, int low, int high) {
        return add(path, new Number(usual, low, high, true));
    }

    private <E extends Entry> E add(String path, E entry) {
        if (path.split("\\.").length != 2) {
            throw new IllegalArgumentException(path + " is not group.name");
        }
        if (entries.putIfAbsent(path, entry) != null) {
            throw new IllegalArgumentException(path + " exists twice");
        }
        return entry;
    }

    public Result load(Path folder) {
        Path file = folder.resolve(fileName());
        entries.values().forEach(Entry::reset);
        content = new JsonObject();
        if (Files.notExists(file)) {
            return save(folder) ? Result.CREATED : Result.UNWRITABLE;
        }
        String text;
        try {
            text = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
        } catch (IOException e) {
            // Locked or not ours to read: play with the usual values and leave the file alone
            return Result.UNWRITABLE;
        }
        JsonObject json = parse(text);
        if (json == null) {
            try {
                Files.move(file, folder.resolve(name + ".broken.json"), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                return Result.UNWRITABLE;
            }
            return save(folder) ? Result.REPAIRED : Result.UNWRITABLE;
        }
        content = json;
        boolean complete = true;
        for (Map.Entry<String, Entry> entry : entries.entrySet()) {
            String[] path = entry.getKey().split("\\.");
            JsonElement group = json.get(path[0]);
            JsonElement value = group != null && group.isJsonObject() ? group.getAsJsonObject().get(path[1]) : null;
            complete &= value != null && value.isJsonPrimitive() && entry.getValue().read(value.getAsJsonPrimitive());
        }
        if (complete) {
            return Result.READ;
        }
        return save(folder) ? Result.COMPLETED : Result.UNWRITABLE;
    }

    private static JsonObject parse(String text) {
        try {
            JsonElement all = JsonParser.parseString(text);
            return all.isJsonObject() ? all.getAsJsonObject() : null;
        } catch (JsonParseException | StackOverflowError e) {
            return null;
        }
    }

    public boolean save(Path folder) {
        content.addProperty("author", "woldan wno91x xafterman xaeonn");
        entries.forEach((path, entry) -> {
            String[] parts = path.split("\\.");
            JsonElement group = content.get(parts[0]);
            if (group == null || !group.isJsonObject()) {
                group = new JsonObject();
                content.add(parts[0], group);
            }
            group.getAsJsonObject().add(parts[1], entry.write());
        });
        Path file = folder.resolve(fileName());
        Path aside = folder.resolve(name + ".new.json");
        try {
            Files.createDirectories(folder);
            String text = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(content) + "\n";
            Files.write(aside, text.getBytes(StandardCharsets.UTF_8));
            try {
                Files.move(aside, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(aside, file, StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
