/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Soils of one chunk as a short text, so the game itself carries them to the screens of the players.
 * In: x and z within the chunk (0 to 15) and the height. Out: two letters per soil, and back.
 * INVARIANT: no letter reaches the range of surrogates, the network code of the game would destroy those.
 * INVARIANT: at most MOST soils, the text always fits into one entity value.
 */
package woldan.chloris.core;

public final class SoilCode {
    public static final int MOST = 2048;
    private static final int FIRST = 0x40;
    private static final int LOWEST = -2048;

    private SoilCode() {
    }

    public static void write(StringBuilder text, int x, int y, int z) {
        text.append((char) (FIRST + (x & 15) + (z & 15) * 16));
        text.append((char) (FIRST + Math.min(4095, Math.max(0, y - LOWEST))));
    }

    public static int count(String text) {
        return text.length() / 2;
    }

    public static int x(String text, int index) {
        return text.charAt(index * 2) - FIRST & 15;
    }

    public static int z(String text, int index) {
        return text.charAt(index * 2) - FIRST >> 4 & 15;
    }

    public static int y(String text, int index) {
        return text.charAt(index * 2 + 1) - FIRST + LOWEST;
    }
}
