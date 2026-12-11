package io.github.buldr1.blockatlas;

import java.nio.file.Path;
import java.util.Comparator;
import java.util.Map;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

final class LocationsScreen extends OptionsSubScreen {
    static final Component TITLE = Component.literal("Locations");
    private static final int BUTTON_WIDTH = 310;
    private final Map<ResourceKey<Level>, Locations> dimensions;

    LocationsScreen(Screen parent, Options options) {
        super(parent, options, TITLE);
        dimensions = Locations.forWorld(minecraft);
    }

    @Override
    protected void addOptions() {
        boolean empty = true;
        for (var entry : dimensions.entrySet()) {
            var store = entry.getValue();
            if (store.entries().isEmpty()) continue;
            empty = false;
            String id = entry.getKey().identifier().toString();
            String dimension = switch (id) {
                case "minecraft:overworld" -> "Overworld";
                case "minecraft:the_nether" -> "Nether";
                case "minecraft:the_end" -> "The End";
                default -> id;
            };
            store.entries().entrySet().stream()
                    .sorted(Comparator.comparing(item -> item.getValue().name(), String.CASE_INSENSITIVE_ORDER))
                    .forEach(item -> addLocation(store, item.getKey(), item.getValue(), dimension));
        }
        if (empty) list.addHeader(Component.literal("No saved locations."));
    }

    private void addLocation(Locations store, Path file, Locations.Marker marker, String dimension) {
        String name = marker.name();
        int nameWidth = BUTTON_WIDTH - 12;
        if (font.width(name) > nameWidth) {
            name = font.plainSubstrByWidth(name, nameWidth - font.width("…")) + "…";
        }
        var label = Component.literal(name).withColor(marker.color().argb & 0xffffff);
        var details = Component.literal(marker.name() + "\n" + dimension + " (" + marker.x() + ", " + marker.y() + ", " + marker.z() + ")");
        var edit = Button.builder(label,
                        button -> minecraft.gui.setScreen(new SetLocationScreen(this, store, file, marker)))
                .width(BUTTON_WIDTH).tooltip(Tooltip.create(details)).build();
        list.addBig(edit);
    }

    void refresh() {
        double scroll = list.scrollAmount();
        layout.removeChildren();
        rebuildWidgets();
        minecraft.gui.setScreen(this);
        list.setScrollAmount(scroll);
    }
}
