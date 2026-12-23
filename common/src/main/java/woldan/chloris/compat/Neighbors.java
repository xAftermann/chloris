/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The soft bridges to NeptuneAudio and NeptuneWater.
 * In: the mods that are there. Out: how a sound of Chloris is played on this client.
 * INVARIANT: asks the loader for the name only and never touches a class of the other mod, so nothing breaks without it.
 * NeptuneAudio filters every sound that has a place in the world. All sounds of Chloris have one, so it muffles and echoes
 * them by itself. Without it Chloris dampens its own sounds under water a little.
 * NeptuneWater changes the color of water and no surface, plants on the water keep their height with it.
 */
package woldan.chloris.compat;

import woldan.chloris.Chloris;

public final class Neighbors {
    public static final String AUDIO = "neptuneaudio";
    public static final String WATER = "neptunewater";

    private Neighbors() {
    }

    /** Whether NeptuneAudio takes care of water and echo. */
    public static boolean audio() {
        return Chloris.platform().isLoaded(AUDIO);
    }

    public static boolean water() {
        return Chloris.platform().isLoaded(WATER);
    }

    /** Volume of a sound with the ear under water. */
    public static float volume(float volume, boolean submerged) {
        return submerged && !audio() ? volume * 0.5F : volume;
    }

    public static float pitch(float pitch, boolean submerged) {
        return submerged && !audio() ? pitch * 0.75F : pitch;
    }

    public static void log() {
        Chloris.LOG.info("NeptuneAudio: {}, NeptuneWater: {}", audio() ? "there" : "not there", water() ? "there" : "not there");
    }
}
