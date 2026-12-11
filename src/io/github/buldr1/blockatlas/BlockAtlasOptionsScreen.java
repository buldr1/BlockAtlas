package io.github.buldr1.blockatlas;

import net.minecraft.client.Options;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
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
        boolean inWorld = minecraft.player != null && Locations.current(minecraft) != null;
        var locations = Button.builder(LocationsScreen.TITLE,
                button -> minecraft.gui.setScreen(new LocationsScreen(this, options))).width(310).build();
        locations.active = inWorld;
        if (!inWorld) locations.setTooltip(Tooltip.create(Component.literal("Join a world to view its locations.")));
        list.addBig(locations);
        var setLocation = Button.builder(SetLocationScreen.TITLE,
                button -> minecraft.gui.setScreen(new SetLocationScreen(this))).width(310).build();
        setLocation.active = inWorld;
        if (!inWorld) setLocation.setTooltip(Tooltip.create(Component.literal("Join a world to set a location.")));
        list.addBig(setLocation);
    }
}
