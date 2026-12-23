/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Tells the player once per start that a newer Chloris is out.
 * In: the ticks of the client and core/ChlorisUpdateChecker. Out: one line in the own chat, nobody else sees it.
 * INVARIANT: with updates.enableUpdateChecker switched off no request is made at all.
 */
package woldan.chloris.client;

import net.minecraft.client.Minecraft;
import woldan.chloris.core.ChlorisConfig;
import woldan.chloris.core.ChlorisUpdateChecker;
import woldan.chloris.platform.client.ChatLine;

public final class UpdateNotice {
    /** Time in the world before the line appears, the messages of the server come first. */
    private static final int WAIT_TICKS = 100;

    private static boolean asked;
    private static boolean told;
    private static int inside;

    private UpdateNotice() {
    }

    /** Called at the end of every client tick. */
    public static void tick(Minecraft game) {
        if (told || !ChlorisConfig.Updates.ENABLED.get()) {
            return;
        }
        if (!asked) {
            asked = true;
            ChlorisUpdateChecker.start();
        }
        inside = game.player == null ? 0 : inside + 1;
        if (inside < WAIT_TICKS || !ChlorisUpdateChecker.ready()) {
            return;
        }
        told = true;
        ChlorisUpdateChecker.Update update = ChlorisUpdateChecker.found();
        if (update != null) {
            ChatLine.update(game.player, update);
        }
    }
}
