/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Which blocks of a world hold worms and until when, sorted by chunk.
 * In: packed block positions, packed chunk positions and the time of the world. Out: the same, and an array for the save.
 * INVARIANT: knows nothing of the game, platform/WormStore writes it to disk and world/WormSoil acts on it.
 * INVARIANT: chunks without soils are dropped at once, so an old world does not collect empty entries.
 */
package woldan.chloris.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class WormLedger {
    private final Map<Long, Patch> chunks = new HashMap<>();

    /** The soils of one chunk. */
    public static final class Patch {
        private final Map<Long, Long> ends = new HashMap<>();
        private final List<Long> order = new ArrayList<>();
        private int version;

        public int size() {
            return order.size();
        }

        /** Any soil, roll goes from 0 to 1. */
        public long pick(double roll) {
            return order.get(Math.min(order.size() - 1, (int) (roll * order.size())));
        }

        public List<Long> soils() {
            return List.copyOf(order);
        }

        /** Changes whenever a soil is added or removed, not when one lasts longer. */
        public int version() {
            return version;
        }

        private void remove(long pos) {
            if (ends.remove(pos) != null) {
                order.remove((Long) pos);
                version++;
            }
        }
    }

    public Map<Long, Patch> chunks() {
        return chunks;
    }

    /** The end of the fertile time, 0 for common soil. */
    public long end(long chunk, long pos) {
        Patch patch = chunks.get(chunk);
        return patch == null ? 0 : patch.ends.getOrDefault(pos, 0L);
    }

    public void put(long chunk, long pos, long end) {
        Patch patch = chunks.computeIfAbsent(chunk, key -> new Patch());
        if (patch.ends.put(pos, end) == null) {
            patch.order.add(pos);
            patch.version++;
        }
    }

    public boolean remove(long chunk, long pos) {
        Patch patch = chunks.get(chunk);
        if (patch == null || !patch.ends.containsKey(pos)) {
            return false;
        }
        patch.remove(pos);
        if (patch.size() == 0) {
            chunks.remove(chunk);
        }
        return true;
    }

    /** Forgets everything that is over. True when something was. */
    public boolean expire(long now) {
        boolean changed = false;
        for (Patch patch : chunks.values()) {
            for (long pos : patch.soils()) {
                if (patch.ends.get(pos) <= now) {
                    patch.remove(pos);
                    changed = true;
                }
            }
        }
        chunks.values().removeIf(patch -> patch.size() == 0);
        return changed;
    }

    public int size() {
        return chunks.values().stream().mapToInt(Patch::size).sum();
    }

    /** Chunk, position and end of every soil in a row. */
    public long[] save() {
        long[] data = new long[size() * 3];
        int i = 0;
        for (Map.Entry<Long, Patch> chunk : chunks.entrySet()) {
            for (long pos : chunk.getValue().order) {
                data[i++] = chunk.getKey();
                data[i++] = pos;
                data[i++] = chunk.getValue().ends.get(pos);
            }
        }
        return data;
    }

    /** A cut off end is ignored. */
    public static WormLedger load(long[] data) {
        WormLedger ledger = new WormLedger();
        for (int i = 0; i + 2 < data.length; i += 3) {
            ledger.put(data[i], data[i + 1], data[i + 2]);
        }
        return ledger;
    }
}
