package io.github.buldr1.blockatlas;

import com.google.gson.Gson;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;

final class Locations {
    static final int MAX_NAME_LENGTH = 32;
    private static final Gson JSON = new Gson();
    private static final System.Logger LOG = System.getLogger("BlockAtlas");
    private static WeakReference<ClientLevel> cachedLevel = new WeakReference<>(null);
    private static Locations cached;

    record Marker(String name, MapColors.Color color, int x, int y, int z) {
        Marker {
            name = name.strip();
            if (name.isEmpty() || name.length() > MAX_NAME_LENGTH) throw new IllegalArgumentException("Invalid location name");
            Objects.requireNonNull(color, "Missing location color");
        }

        BlockPos blockPos() {
            return new BlockPos(x, y, z);
        }
    }

    private final Path directory;
    private final Map<Path, Marker> markers = new LinkedHashMap<>();
    private final Map<Path, Marker> entries = Collections.unmodifiableMap(markers);
    private final Collection<Marker> view = entries.values();

    Locations(Path directory) {
        this.directory = directory;
        try (var files = Files.newDirectoryStream(directory, "*.json")) {
            for (var file : files) {
                try (var reader = Files.newBufferedReader(file)) {
                    Marker marker = JSON.fromJson(reader, Marker.class);
                    if (marker != null) markers.put(file, marker);
                } catch (IOException | RuntimeException error) {
                    LOG.log(System.Logger.Level.WARNING, "Could not read location " + file, error);
                }
            }
        } catch (NoSuchFileException firstVisit) {
            // Create the directory only when the player saves a marker.
        } catch (IOException error) {
            LOG.log(System.Logger.Level.WARNING, "Could not read locations in " + directory, error);
        }
    }

    static Locations current(Minecraft client) {
        var level = client.level;
        if (level == null) return null;
        if (cachedLevel.get() == level && cached != null) return cached;
        String world = worldKey(client);
        if (world == null) return null;
        cached = new Locations(directory(world, level.dimension()));
        cachedLevel = new WeakReference<>(level);
        return cached;
    }

    static Map<ResourceKey<Level>, Locations> forWorld(Minecraft client) {
        var current = current(client);
        if (current == null) return Map.of();
        var activeDimension = client.level.dimension();
        Map<ResourceKey<Level>, Locations> result = new LinkedHashMap<>();
        result.put(activeDimension, current);
        var connection = client.getConnection();
        if (connection != null) {
            String world = worldKey(client);
            connection.levels().stream()
                    .filter(dimension -> !dimension.equals(activeDimension))
                    .sorted(Comparator.comparing(ResourceKey::identifier))
                    .forEach(dimension -> result.put(dimension, new Locations(directory(world, dimension))));
        }
        return result;
    }

    private static String worldKey(Minecraft client) {
        var server = client.getSingleplayerServer();
        if (server != null) {
            return "save:" + server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
        }
        var remote = client.getCurrentServer();
        return remote == null ? null : "server:" + remote.ip.strip().toLowerCase(Locale.ROOT);
    }

    private static Path directory(String world, ResourceKey<Level> dimension) {
        String scope = world + "\n" + dimension.identifier();
        String key = UUID.nameUUIDFromBytes(scope.getBytes(StandardCharsets.UTF_8)).toString();
        return FabricLoader.getInstance().getConfigDir().resolve("blockatlas/locations").resolve(key);
    }

    Collection<Marker> markers() {
        return view;
    }

    Map<Path, Marker> entries() {
        return entries;
    }

    void add(String name, MapColors.Color color, BlockPos pos) throws IOException {
        var marker = new Marker(name, color, pos.getX(), pos.getY(), pos.getZ());
        write(directory.resolve(UUID.randomUUID() + ".json"), marker);
    }

    void update(Path file, String name, MapColors.Color color) throws IOException {
        var original = markers.get(file);
        if (original == null) throw new IOException("Location no longer exists");
        write(file, new Marker(name, color, original.x(), original.y(), original.z()));
    }

    void remove(Path file) throws IOException {
        if (!markers.containsKey(file)) return;
        Files.deleteIfExists(file);
        markers.remove(file);
    }

    private void write(Path target, Marker marker) throws IOException {
        Files.createDirectories(directory);
        Path temp = Files.createTempFile(directory, "location-", ".tmp");
        try {
            Files.writeString(temp, JSON.toJson(marker));
            try {
                Files.move(temp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException unsupported) {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
        markers.put(target, marker);
    }
}
