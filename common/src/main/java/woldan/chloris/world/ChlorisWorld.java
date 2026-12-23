/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The clock of everything alive that is no block.
 * In: every tick of a world, from mixin/ServerLevelMixin. Out: one step of WormSoil per second and one of InsectLife per two.
 * INVARIANT: the only place where Chloris runs all the time. Worlds take turns, so they do not all work in the same tick.
 */
package woldan.chloris.world;

import net.minecraft.server.level.ServerLevel;
import woldan.chloris.core.WormRules;
import woldan.chloris.platform.WormStore;

public final class ChlorisWorld {
    private ChlorisWorld() {
    }

    public static void tick(ServerLevel level) {
        if (level.players().isEmpty() && WormStore.of(level).ledger.chunks().isEmpty()) {
            return;
        }
        long turn = level.getGameTime() + Math.floorMod(level.dimension().hashCode(), WormRules.STEP);
        if (turn % WormRules.STEP == 0) {
            WormSoil.step(level);
        }
        if (turn % 40 == 10) {
            InsectLife.step(level);
        }
    }
}
