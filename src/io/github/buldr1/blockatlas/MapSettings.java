package io.github.buldr1.blockatlas;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public final class MapSettings {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("blockatlas-map.txt");
    private static boolean enabled = load();

    private static boolean load() {
        try {
            return !Files.readString(FILE).trim().equalsIgnoreCase("false");
        } catch (NoSuchFileException missing) {
            return true;
        } catch (IOException error) {
            warn(error);
            return true;
        }
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void setEnabled(boolean value) {
        enabled = value;
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, Boolean.toString(value));
        } catch (IOException error) {
            warn(error);
        }
    }

    private static void warn(IOException error) {
        System.getLogger("BlockAtlas").log(System.Logger.Level.WARNING, "Could not access " + FILE, error);
    }

    private MapSettings() {}
}
