package io.github.buldr1.blockatlas;

import net.minecraft.client.Options;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.Component;

public final class BlockAtlasOptionsScreen extends OptionsSubScreen {
    public static final Component TITLE = Component.literal("BlockAtlas");

    public BlockAtlasOptionsScreen(Screen parent, Options options) {
        super(parent, options, TITLE);
    }

    @Override
    protected void addOptions() {
        var toggle = CycleButton.onOffBuilder(MapSettings.isEnabled()).create(
                0, 0, 150, 20, Component.literal("Map"),
                (button, value) -> MapSettings.setEnabled(value));
        var colors = CycleButton.builder(color -> color.label, MapColors.color())
                .withValues(MapColors.Color.values()).displayOnlyValue()
                .create(0, 0, 150, 20, Component.literal("Map color"),
                        (button, value) -> MapColors.select(value));
        list.addSmall(toggle, colors);
    }
}
