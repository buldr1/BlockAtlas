package io.github.buldr1.blockatlas;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;

final class MapColors {
    private MapColors() {}

    enum Color {
        RED("Red", 0xffff2424), PURPLE("Purple", 0xffaa55ff),
        BLACK("Black", 0xff000000), WHITE("White", 0xffffffff), YELLOW("Yellow", 0xffffff00);

        final int argb;
        final Component label;

        Color(String name, int argb) {
            this.argb = argb;
            this.label = Component.literal(name).withColor(argb & 0xffffff);
        }
    }

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("blockatlas-colors.properties");
    private static Color color = load();

    private static Color load() {
        var settings = new Properties();
        try (var reader = Files.newBufferedReader(FILE)) {
            settings.load(reader);
            return Color.valueOf(settings.getProperty("color", settings.getProperty("NORTH", "RED")));
        } catch (NoSuchFileException missing) {
            return Color.RED;
        } catch (IOException | IllegalArgumentException error) {
            warn(error);
            return Color.RED;
        }
    }

    static Color color() {
        return color;
    }

    static void select(Color value) {
        color = value;
        var settings = new Properties();
        settings.setProperty("color", value.name());
        try {
            Files.createDirectories(FILE.getParent());
            try (var writer = Files.newBufferedWriter(FILE)) {
                settings.store(writer, "BlockAtlas map colors");
            }
        } catch (IOException error) {
            warn(error);
        }
    }

    private static void warn(Exception error) {
        System.getLogger("BlockAtlas").log(System.Logger.Level.WARNING, "Could not access " + FILE, error);
    }
}
