package io.github.buldr1.blockatlas;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.blockentity.state.BeaconRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public final class LocationOverlay {
    private static final int PIN_RADIUS = 3;

    private LocationOverlay() {}

    public static void extractBeams(float partialTick, LevelRenderState state) {
        var client = Minecraft.getInstance();
        var locations = Locations.current(client);
        if (locations == null || locations.markers().isEmpty()) return;
        var chunks = client.level.getChunkSource();
        float time = Math.floorMod(client.level.getGameTime(), 40) + partialTick;
        for (var marker : locations.markers()) {
            // Request only a real chunk already present in this client's cache.
            if (chunks.getChunk(marker.x() >> 4, marker.z() >> 4, ChunkStatus.FULL, false) == null) continue;
            var beam = new BeaconRenderState();
            beam.blockEntityType = BlockEntityTypes.BEACON;
            beam.blockPos = marker.blockPos();
            beam.animationTime = time;
            beam.beamRadiusScale = 1;
            beam.sections = List.of(new BeaconRenderState.Section(marker.color().argb, BeaconRenderer.MAX_RENDER_Y));
            state.blockEntityRenderStates.add(beam);
        }
    }

    public static void drawLabels(GuiGraphicsExtractor gui, DeltaTracker delta) {
        var client = Minecraft.getInstance();
        var locations = Locations.current(client);
        if (client.player == null || locations == null || locations.markers().isEmpty()) return;
        var camera = client.gameRenderer.mainCamera();
        var eye = camera.position();
        var projection = camera.getViewRotationProjectionMatrix(new Matrix4f());
        var clip = new Vector4f();
        var occupied = new ArrayList<ScreenRectangle>();
        var player = client.player.getPosition(delta.getGameTimeDeltaPartialTick(false));
        for (var marker : locations.markers()) {
            double x = marker.x() + 0.5;
            double z = marker.z() + 0.5;
            long meters = Math.round(Math.sqrt(player.distanceToSqr(x, marker.y(), z)));
            int screenX, screenY;
            if (client.player.blockPosition().equals(marker.blockPos()) && !camera.isDetached()) {
                // Directly above the player, a projected label would be outside their field of view.
                screenX = gui.guiWidth() / 2;
                screenY = gui.guiHeight() / 2 - 22;
                meters = 0;
            } else {
                clip.set((float)(x - eye.x), (float)(marker.y() + 2 - eye.y), (float)(z - eye.z), 1);
                projection.transform(clip);
                if (clip.w <= 0 || Math.abs(clip.x) > clip.w || Math.abs(clip.y) > clip.w) continue;
                screenX = Math.round((1 + clip.x / clip.w) * gui.guiWidth() / 2);
                screenY = Math.round((1 - clip.y / clip.w) * gui.guiHeight() / 2);
            }
            drawLabel(gui, client, marker, meters, screenX, screenY, occupied);
        }
    }

    private static void drawLabel(GuiGraphicsExtractor gui, Minecraft client, Locations.Marker marker, long meters,
                                  int centerX, int centerY, List<ScreenRectangle> occupied) {
        String text = marker.name() + "  " + meters + " m";
        int width = client.font.width(text) + 13;
        int height = client.font.lineHeight + 4;
        int x = Math.clamp(centerX - width / 2, 0, Math.max(0, gui.guiWidth() - width));
        int top = Math.clamp(centerY - height / 2, 0, Math.max(0, gui.guiHeight() - height));
        // Stack labels that project onto the same part of the screen.
        for (int y = top; y + height <= gui.guiHeight(); y += height + 1) {
            var bounds = new ScreenRectangle(x, y, width, height);
            if (occupied.stream().anyMatch(bounds::overlaps)) continue;
            occupied.add(bounds);
            gui.fill(x, y, x + width, y + height, 0xc0181818);
            drawPin(gui, x + 5, y + height / 2, marker.color().argb);
            gui.text(client.font, text, x + 10, y + 2, 0xffffffff, false);
            return;
        }
    }

    static void drawMapPins(GuiGraphicsExtractor gui, Minecraft client, Vec3 player, int centerX, int centerY,
                            double pixelsPerBlock, double radius, boolean showEdgePins) {
        var locations = Locations.current(client);
        if (locations == null) return;
        double limit = radius - PIN_RADIUS;
        if (limit <= 0) return;
        for (var marker : locations.markers()) {
            double dx = (marker.x() + 0.5 - player.x) * pixelsPerBlock;
            double dz = (marker.z() + 0.5 - player.z) * pixelsPerBlock;
            double distanceSquared = dx * dx + dz * dz;
            if (distanceSquared > limit * limit) {
                if (!showEdgePins) continue;
                double scale = limit / Math.sqrt(distanceSquared);
                dx *= scale;
                dz *= scale;
            }
            drawPin(gui, centerX + (int)Math.round(dx), centerY + (int)Math.round(dz), marker.color().argb);
        }
    }

    private static void drawPin(GuiGraphicsExtractor gui, int x, int y, int color) {
        int outline = color == 0xff000000 ? 0xffeeeeee : 0xff171717;
        for (int row = -PIN_RADIUS; row <= PIN_RADIUS; row++) {
            int halfWidth = PIN_RADIUS - Math.abs(row);
            gui.fill(x - halfWidth, y + row, x + halfWidth + 1, y + row + 1, outline);
            if (halfWidth > 0) gui.fill(x - halfWidth + 1, y + row, x + halfWidth, y + row + 1, color);
        }
    }
}
