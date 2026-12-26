/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The soft bridges to NeptuneAudio and NeptuneWater.
 * In: the mods that are there. Out: how a sound of Chloris is played on this client.
 * INVARIANT: asks the loader for the name only and never touches a class of the other mod, so nothing breaks without it.
 * The one question to Iris, Oculus and OptiFine goes through their public names by reflection, no answer means no shader pack.
 * NeptuneAudio filters every sound that has a place in the world. All sounds of Chloris have one, so it muffles and echoes
 * them by itself. Without it Chloris dampens its own sounds under water a little.
 * NeptuneWater changes the color of water and no surface, plants on the water keep their height with it.
 */
package woldan.chloris.compat;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.Callable;
import woldan.chloris.Chloris;

public final class Neighbors {
    public static final String AUDIO = "neptuneaudio";
    public static final String WATER = "neptunewater";

    /** Looked up with the first drawing, the mods that answer are ready by then. */
    private static final class Shaders {
        private static final Callable<Object> ON = shaderSwitch();
    }

    private Neighbors() {
    }

    /** Whether NeptuneAudio takes care of water and echo. */
    public static boolean audio() {
        return Chloris.platform().isLoaded(AUDIO);
    }

    public static boolean water() {
        return Chloris.platform().isLoaded(WATER);
    }

    /** Whether a shader pack draws the world at this moment. */
    public static boolean shaders() {
        try {
            return Shaders.ON != null && Boolean.TRUE.equals(Shaders.ON.call());
        } catch (Exception silent) {
            return false;
        }
    }

    private static Callable<Object> shaderSwitch() {
        // Iris and newer Oculus, then older Oculus, then OptiFine
        for (String name : new String[] {"net.irisshaders.iris.api.v0.IrisApi", "net.coderbot.iris.api.v0.IrisApi"}) {
            try {
                Class<?> type = Class.forName(name);
                Object iris = type.getMethod("getInstance").invoke(null);
                Method on = type.getMethod("isShaderPackInUse");
                return () -> on.invoke(iris);
            } catch (ReflectiveOperationException | LinkageError missing) {
                // The next name may be there
            }
        }
        try {
            Field on = Class.forName("net.optifine.shaders.Shaders").getField("shaderPackLoaded");
            return () -> on.get(null);
        } catch (ReflectiveOperationException | LinkageError missing) {
            return null;
        }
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
