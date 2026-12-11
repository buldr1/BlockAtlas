package io.github.buldr1.blockatlas;

import java.io.IOException;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

final class SetLocationScreen extends Screen {
    static final Component TITLE = Component.literal("Set Location");
    private static final Component NAME = Component.literal("Name");
    private static final Component DELETE = Component.translatable("selectWorld.delete");
    private final Screen parent;
    private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
    private final Locations currentLocations;
    private final Locations locations;
    private final Path file;
    private final Locations.Marker marker;
    private MapColors.Color color;
    private EditBox name;
    private StringWidget status;

    SetLocationScreen(Screen parent) {
        this(parent, Locations.current(Minecraft.getInstance()), null, null);
    }

    SetLocationScreen(Screen parent, Locations locations, Path file, Locations.Marker marker) {
        super(marker == null ? TITLE : Component.literal("Edit Location"));
        this.parent = parent;
        currentLocations = Locations.current(minecraft);
        this.locations = locations;
        this.file = file;
        this.marker = marker;
        color = marker == null ? MapColors.color() : marker.color();
    }

    @Override
    protected void init() {
        layout.addTitleHeader(title, font);
        var form = layout.addToContents(LinearLayout.vertical().spacing(5));
        form.addChild(new StringWidget(NAME, font));
        name = form.addChild(new EditBox(font, 204, 20, NAME));
        name.setMaxLength(Locations.MAX_NAME_LENGTH);
        form.addChild(CycleButton.builder(value -> value.label, color)
                .withValues(MapColors.Color.values())
                .create(0, 0, 204, 20, Component.literal("Color"), (button, value) -> color = value));
        if (marker != null) {
            form.addChild(Button.builder(DELETE, button -> confirmDelete()).width(204).build());
        }
        status = form.addChild(new StringWidget(Component.empty(), font));

        var buttons = layout.addToFooter(LinearLayout.horizontal().spacing(4));
        var saveLabel = Component.literal(marker == null ? "SET" : "Save");
        var set = buttons.addChild(Button.builder(saveLabel, button -> save()).width(100).build());
        buttons.addChild(Button.builder(CommonComponents.GUI_CANCEL, button -> onClose()).width(100).build());
        set.active = false;
        name.setResponder(value -> set.active = locations != null && !value.isBlank());
        if (marker != null) name.setValue(marker.name());
        layout.visitWidgets(this::addRenderableWidget);
        repositionElements();
    }

    @Override
    protected void repositionElements() {
        layout.arrangeElements();
    }

    @Override
    protected void setInitialFocus() {
        setInitialFocus(name);
    }

    private void save() {
        if (!stillInWorld()) {
            onClose();
            return;
        }
        try {
            if (file == null) {
                locations.add(name.getValue(), color, minecraft.player.blockPosition());
            } else {
                locations.update(file, name.getValue(), color);
            }
        } catch (IOException error) {
            showError("Could not save this location.", error);
            return;
        }
        finish();
    }

    private void confirmDelete() {
        var details = Component.literal(marker.name() + " (" + marker.x() + ", " + marker.y() + ", " + marker.z() + ")");
        minecraft.gui.setScreen(new ConfirmScreen(confirmed -> {
            if (!confirmed) {
                minecraft.gui.setScreen(this);
                return;
            }
            if (!stillInWorld()) {
                onClose();
                return;
            }
            try {
                locations.remove(file);
            } catch (IOException error) {
                minecraft.gui.setScreen(this);
                showError("Could not delete this location.", error);
                return;
            }
            finish();
        }, Component.literal("Delete location?"), details, DELETE, CommonComponents.GUI_CANCEL));
    }

    private boolean stillInWorld() {
        return minecraft.player != null && locations != null && Locations.current(minecraft) == currentLocations;
    }

    private void showError(String message, IOException error) {
        System.getLogger("BlockAtlas").log(System.Logger.Level.WARNING, message, error);
        status.setMessage(Component.literal(message).withColor(0xff7777));
        repositionElements();
    }

    private void finish() {
        if (parent instanceof LocationsScreen locationsScreen) {
            locationsScreen.refresh();
        } else {
            minecraft.gui.setScreen(null);
        }
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
