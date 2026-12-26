/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Puts the lines of core/Guide below the name of an item.
 * In: the item and the finished tooltip of the game. Out: the same tooltip with our lines after the name.
 * INVARIANT: only things of Chloris get lines, an empty tooltip stays empty.
 * INVARIANT: without a player it is the search of the creative inventory that asks, it gets no lines and never touches the font.
 */
package woldan.chloris.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import woldan.chloris.Chloris;
import woldan.chloris.core.ChlorisConfig;
import woldan.chloris.core.Guide;

public final class GuideLines {
    /** The game itself never breaks a line of a tooltip. */
    private static final int WIDE = 200;

    // The tooltip is asked for in every frame
    private static Item last;
    private static Language language;
    private static List<Component> lines = List.of();

    private GuideLines() {
    }

    public static List<Component> with(ItemStack stack, Player player, List<Component> tooltip) {
        if (player == null || tooltip.isEmpty() || !ChlorisConfig.Hints.LINES.get() || !Minecraft.getInstance().isSameThread()) {
            return tooltip;
        }
        Item item = stack.getItem();
        if (item != last || language != Language.getInstance()) {
            last = item;
            language = Language.getInstance();
            var name = BuiltInRegistries.ITEM.getKey(item);
            lines = name.getNamespace().equals(Chloris.ID) ? written(name.getPath()) : List.of();
        }
        if (lines.isEmpty()) {
            return tooltip;
        }
        List<Component> all = new ArrayList<>(tooltip);
        all.addAll(1, lines);
        return all;
    }

    private static List<Component> written(String path) {
        List<Component> all = new ArrayList<>();
        for (Guide.Line line : Guide.about(path)) {
            ChatFormatting color = switch (line.tone()) {
                case EFFECT -> ChatFormatting.BLUE;
                case PLACE -> ChatFormatting.DARK_GREEN;
                default -> ChatFormatting.GRAY;
            };
            for (FormattedText part : Minecraft.getInstance().font.getSplitter().splitLines(text(line), WIDE, Style.EMPTY)) {
                all.add(Component.literal(part.getString()).withStyle(color));
            }
        }
        return all;
    }

    /** A line of the guide in the language of the player. */
    static Component text(Guide.Line line) {
        List<Component> parts = new ArrayList<>();
        for (String part : line.parts()) {
            parts.add(part.contains(".") ? Component.translatable(part) : Component.literal(part));
        }
        if (line.list()) {
            MutableComponent joined = Component.empty();
            for (int i = 0; i < parts.size(); i++) {
                joined.append(i == 0 ? "" : ", ").append(parts.get(i));
            }
            return Component.translatable(line.key(), joined);
        }
        return Component.translatable(line.key(), parts.toArray());
    }
}
