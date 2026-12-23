/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The line in the chat about a newer version.
 * In: the player and the update. Out: a text whose version is a link to the page of the mod.
 * INVARIANT: only shown on this computer, no packet leaves it. A click asks before it opens the page, as in every chat.
 */
package woldan.chloris.platform.client;

import net.minecraft.ChatFormatting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import woldan.chloris.core.ChlorisUpdateChecker;

public final class ChatLine {
    private ChatLine() {
    }

    private static ClickEvent opens(String link) {
        //? if >=1.21.5
        return new ClickEvent.OpenUrl(java.net.URI.create(link));
        //? else
        //~ return new ClickEvent(ClickEvent.Action.OPEN_URL, link);
        //? end
    }

    public static void update(LocalPlayer player, ChlorisUpdateChecker.Update update) {
        Component version = Component.literal("Chloris " + update.version()).withStyle(style -> style
                .withClickEvent(opens(update.link())).withColor(ChatFormatting.GREEN).withUnderlined(true));
        player.displayClientMessage(Component.translatable("chloris.update.available", version).withStyle(ChatFormatting.DARK_GREEN), false);
    }
}
