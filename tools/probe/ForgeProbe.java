/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Keeps the game test server of Forge running until the probe is done, that server needs no agreement.
 * In: nothing. Out: a passed test. tools/smoke.py --probe copies this file, it is never part of a jar.
 * INVARIANT: the igloo of the game is only there because a test has to name some structure.
 */
package woldan.chloris;

//? if >=1.21.5
import java.util.function.Consumer;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import woldan.chloris.registry.ChlorisRegistry;
//? else
//~ import net.minecraft.gametest.framework.GameTest;
//~ import net.minecraft.gametest.framework.GameTestHelper;
//~ import net.minecraftforge.gametest.GameTestHolder;
//? end
//? if >=1.20.2 && <1.21.5
//~ import net.minecraftforge.gametest.GameTestDontPrefix;
//? elif <1.20.2
//~ import net.minecraftforge.gametest.PrefixGameTestTemplate;
//? end

//? if <1.21.5
//~ @GameTestHolder("minecraft")
//? end
//? if >=1.20.2 && <1.21.5
//~ @GameTestDontPrefix
//? elif <1.20.2
//~ @PrefixGameTestTemplate(false)
//? end
public class ForgeProbe {
    //? if >=1.21.5
    /** Since 1.21.5 a test is an entry in a registry, tools/smoke.py adds the data file that starts it. */
    public static void add() {
        ChlorisRegistry.<Consumer<GameTestHelper>>add(Registries.TEST_FUNCTION, "probe", key -> ForgeProbe::probe);
    }
    //? end

    //? if <1.21.5
    //~ @GameTest(template = "igloo/top", timeoutTicks = 100000)
    //? end
    public static void probe(GameTestHelper helper) {
        helper.onEachTick(() -> {
            if (Probe.finished) {
                helper.succeed();
            }
        });
    }
}
