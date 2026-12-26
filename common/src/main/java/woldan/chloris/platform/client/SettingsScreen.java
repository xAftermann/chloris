/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The settings of Chloris inside the game: a page with all groups and one page for each of them.
 * In: the entries of both config files. Out: changed entries, written to the files when a page is left.
 * INVARIANT: knows no setting by name. A new line in core/ChlorisConfig shows up by itself, its texts stand in tools/guidedata.py.
 * INVARIANT: the settings of the world are those of this computer. They count in own worlds and never travel to a server.
 */
package woldan.chloris.platform.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import woldan.chloris.Chloris;
import woldan.chloris.core.ChlorisConfig;
import woldan.chloris.core.ConfigFile;
import woldan.chloris.core.Dial;

public final class SettingsScreen extends Screen {
    private static final String KEY = "options.chloris.";
    private static final int GAP = 10;
    private static final int TOP = 32;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int SOFT = 0xFFD8D8D8;

    private final Screen before;
    /** Null on the first page. */
    private final ConfigFile file;
    private final String group;

    private SettingsScreen(Screen before, Component title, ConfigFile file, String group) {
        super(title);
        this.before = before;
        this.file = file;
        this.group = group;
    }

    public static Screen open(Screen before) {
        return new SettingsScreen(before, Component.translatable("options.chloris.screen.title"), null, null);
    }

    /** The button for the options of the game. */
    public static Button button(Screen options) {
        return Button.builder(Component.translatable("options.chloris.screen.button"), pressed -> Minecraft.getInstance().setScreen(open(options)))
                .bounds(corner(options.width), 6, 90, 20).build();
    }

    /** Above the right end of the buttons of the game, whatever the width of the window. */
    public static int corner(int width) {
        return width / 2 + 65;
    }

    // ---------------------------------------------------------------- places

    private int wide() {
        return Math.min(200, (width - 3 * GAP) / 2);
    }

    private int column(int side) {
        return side == 0 ? width / 2 - GAP / 2 - wide() : width / 2 + GAP / 2;
    }

    /** Rows move together on a low window, the buttons at the bottom stay free. */
    private int row(int rows) {
        return Math.max(20, Math.min(24, (height - TOP - 32) / rows));
    }

    // ---------------------------------------------------------------- pages

    @Override
    protected void init() {
        if (file == null) {
            groups(ChlorisConfig.CLIENT, 0);
            groups(ChlorisConfig.COMMON, 1);
            addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, pressed -> onClose()).bounds(width / 2 - 100, height - 26, 200, 20).build());
            return;
        }
        Map<String, ConfigFile.Entry> entries = file.group(group);
        List<AbstractWidget> widgets = new ArrayList<>();
        entries.forEach((name, entry) -> widgets.add(widget(name, entry)));
        int rows = (widgets.size() + 1) / 2;
        for (int i = 0; i < widgets.size(); i++) {
            AbstractWidget widget = widgets.get(i);
            widget.setX(column(i % 2));
            widget.setY(TOP + i / 2 * row(rows));
            addRenderableWidget(widget);
        }
        addRenderableWidget(Button.builder(Component.translatable("options.chloris.screen.usual"), pressed -> {
            entries.values().forEach(ConfigFile.Entry::reset);
            rebuildWidgets();
        }).bounds(column(0), height - 26, wide(), 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, pressed -> onClose()).bounds(column(1), height - 26, wide(), 20).build());
    }

    private void groups(ConfigFile from, int side) {
        int y = TOP + 14;
        for (String name : from.groups()) {
            Component title = Component.translatable(KEY + name);
            addRenderableWidget(Button.builder(title, pressed -> minecraft.setScreen(new SettingsScreen(this, title, from, name)))
                    .bounds(column(side), y, wide(), 20).build());
            y += 22;
        }
    }

    private AbstractWidget widget(String name, ConfigFile.Entry entry) {
        String key = KEY + group + "." + name;
        Component title = Component.translatable(key);
        AbstractWidget widget;
        if (entry instanceof ConfigFile.Flag flag) {
            widget = Button.builder(CommonComponents.optionStatus(title, flag.get()), pressed -> {
                flag.set(!flag.get());
                pressed.setMessage(CommonComponents.optionStatus(title, flag.get()));
            }).size(wide(), 20).build();
        } else {
            widget = new Slider(wide(), title, (ConfigFile.Number) entry);
        }
        widget.setTooltip(Tooltip.create(Component.translatable(key + ".tip")));
        return widget;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partial) {
        //? if <1.20.2
        //~ renderBackground(graphics);
        //? end
        super.render(graphics, mouseX, mouseY, partial);
        graphics.drawCenteredString(font, title, width / 2, 12, WHITE);
        if (file != null) {
            return;
        }
        graphics.drawCenteredString(font, Component.translatable("options.chloris.screen.own"), column(0) + wide() / 2, TOP, SOFT);
        graphics.drawCenteredString(font, Component.translatable("options.chloris.screen.world"), column(1) + wide() / 2, TOP, SOFT);
        // Below the shorter column there is room for the words about servers
        int y = TOP + 14 + ChlorisConfig.CLIENT.groups().size() * 22 + 6;
        for (FormattedCharSequence line : font.split(Component.translatable("options.chloris.screen.world.note"), wide())) {
            graphics.drawString(font, line, column(0), y, SOFT);
            y += 10;
        }
    }

    @Override
    public void onClose() {
        minecraft.setScreen(before);
    }

    @Override
    public void removed() {
        if (file != null && !file.save(Chloris.platform().configDir())) {
            Chloris.LOG.warn("{} could not be written", file.fileName());
        }
    }

    private static final class Slider extends AbstractSliderButton {
        private final Component title;
        private final ConfigFile.Number number;

        private Slider(int wide, Component title, ConfigFile.Number number) {
            super(0, 0, wide, 20, Component.empty(), Dial.place(number));
            this.title = title;
            this.number = number;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            // Both keys belong to the game
            String form = Dial.percent(number) ? "options.percent_value" : "options.generic_value";
            setMessage(Component.translatable(form, title, Dial.text(number)));
        }

        @Override
        protected void applyValue() {
            Dial.turn(number, value);
        }
    }
}
