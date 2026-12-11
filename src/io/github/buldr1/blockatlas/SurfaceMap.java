package io.github.buldr1.blockatlas;

import java.lang.ref.WeakReference;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;

public final class SurfaceMap {
    private static final Component NORTH = Component.literal("N").withStyle(ChatFormatting.BOLD);
    private static final int MINI_DIAMETER = 114;
    private static final double RANGE_SCALE = Math.sqrt(1.05);
    private static final int EMPTY = 0xff252a30;
    private static final SurfaceMap MINI = new SurfaceMap(41, 2, "terrain");
    private static final SurfaceMap LARGE = new SurfaceMap(81, 4, "terrain_large");
    private static WeakReference<ClientLevel> expandedWorld = new WeakReference<>(null);
    private static final long TRANSITION_NANOS = 300_000_000L;
    private static boolean expanding;
    private static double startProgress;
    private static long transitionStart;
    private final int side, step, grid, tex;
    private final int[] rim, terrain;
    private final Identifier textureId;
    private DynamicTexture texture;
    private int[] colors, scratch;
    private WeakReference<ClientLevel> lastLevel = new WeakReference<>(null);
    private int originX, originZ, refreshRow;
    private long nextRefresh;

    private SurfaceMap(int side, int step, String path) {
        this.side = side;
        this.step = step;
        this.grid = side + 2;
        this.tex = side + 15;
        this.rim = circleInsets(grid);
        this.terrain = circleInsets(side);
        this.textureId = Identifier.fromNamespaceAndPath("minimapa", path);
        this.colors = new int[tex * tex];
        this.scratch = new int[tex * tex];
    }

    public static void toggleExpanded(ClientLevel level) {
        if (!MapSettings.isEnabled()) return;
        long now = System.nanoTime();
        boolean sameWorld = expandedWorld.get() == level;
        startProgress = sameWorld ? progress(now) : 0;
        expanding = !sameWorld || !expanding;
        transitionStart = now;
        expandedWorld = new WeakReference<>(level);
    }

    private static double progress(long now) {
        double elapsed = (double)(now - transitionStart) / TRANSITION_NANOS;
        return Math.clamp(startProgress + (expanding ? elapsed : -elapsed), 0, 1);
    }
    // First occupied cell in each row of a disk, measured from its left edge.
    private static int[] circleInsets(int size) {
        int[] insets = new int[size];
        for (int row = 0; row < size; row++) {
            int dy = 2 * row + 1 - size;
            int col = 0;
            while (true) {
                int dx = 2 * col + 1 - size;
                if (dx * dx + dy * dy <= size * size) break;
                col++;
            }
            insets[row] = col;
        }
        return insets;
    }

    private int edge(int cell, int diameter) {
        return (cell * diameter + grid / 2) / grid;
    }

    public static void draw(GuiGraphicsExtractor gui, DeltaTracker delta) {
        if (!MapSettings.isEnabled()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        double t = expandedWorld.get() == mc.level ? progress(System.nanoTime()) : 0;
        double blend = t * t * (3 - 2 * t);
        // Leave room below the coordinate label for the hotbar and status bars.
        int availableHeight = gui.guiHeight() - 52;
        int largeDiameter = Math.max(1, Math.min(gui.guiWidth() - 32, availableHeight - 26));
        int diameter = (int)Math.round(MINI_DIAMETER + (largeDiameter - MINI_DIAMETER) * blend);
        int left = (int)Math.round(5 + ((gui.guiWidth() - largeDiameter) / 2.0 - 5) * blend);
        int top = (int)Math.round(13 + ((availableHeight - largeDiameter) / 2.0 - 13) * blend);
        SurfaceMap map = t > 0 ? LARGE : MINI;
        double blockSpan = MINI.grid * MINI.step + (LARGE.grid * LARGE.step - MINI.grid * MINI.step) * blend;
        map.render(gui, delta, mc, left, top, diameter, blockSpan * RANGE_SCALE);
    }

    private void render(GuiGraphicsExtractor gui, DeltaTracker delta, Minecraft mc, int left, int top, int diameter, double blockSpan) {
        int x = mc.player.getBlockX();
        int z = mc.player.getBlockZ();
        float partial = delta.getGameTimeDeltaPartialTick(false);
        var position = mc.player.getPosition(partial);
        updateTexture(mc, position.x(), position.z());
        double pixelsPerCell = diameter * (double) step / blockSpan;
        double uCenter = position.x() / step - originX;
        double vCenter = position.z() / step - originZ;
        for (int row = 0; row < grid; row++) {
            gui.fill(left + edge(rim[row], diameter), top + edge(row, diameter),
                    left + diameter - edge(rim[row], diameter), top + edge(row + 1, diameter), 0xff12181d);
        }
        for (int row = 0; row < side; row++) {
            int x0 = edge(terrain[row] + 1, diameter);
            int x1 = diameter - x0;
            int y0 = edge(row + 1, diameter);
            int y1 = edge(row + 2, diameter);
            gui.blit(textureId, left + x0, top + y0, left + x1, top + y1,
                    uv(uCenter, x0, pixelsPerCell, diameter), uv(uCenter, x1, pixelsPerCell, diameter),
                    uv(vCenter, y0, pixelsPerCell, diameter), uv(vCenter, y1, pixelsPerCell, diameter));
        }
        int px = left + diameter / 2;
        int pz = top + diameter / 2;
        boolean showNames = this == LARGE && expanding;
        drawEntities(gui, mc, position, partial, px, pz, diameter / blockSpan,
                diameter * side / (2.0 * grid), showNames);
        LocationOverlay.drawMapPins(gui, mc, position, px, pz, diameter / blockSpan,
                diameter * side / (2.0 * grid), this == MINI);
        PlayerFaceExtractor.extractRenderState(gui, mc.player.getSkin().body().texturePath(),
                px - 4, pz - 4, 8, mc.player.isModelPartShown(PlayerModelPart.HAT), false, 0xffffffff);
        drawDirectionArrow(gui, px, pz, mc.player.getViewYRot(partial));
        if (showNames) drawLabel(gui, mc, mc.player.getGameProfile().name(), px, pz - 16);
        gui.text(mc.font, NORTH, px - mc.font.width(NORTH) / 2, top - 10, MapColors.color().argb);
        String coordinates = "X: " + x + " / Y: " + mc.player.getBlockY() + " / Z: " + z;
        long ticks = mc.level.getOverworldClockTime();
        int minute = MapClock.minuteOfDay(ticks);
        String clock = MapClock.formatMinute(minute);
        String prefix = coordinates + "  |  ";
        int iconSize = 9;
        int gap = 5;
        int prefixWidth = mc.font.width(prefix);
        int clockWidth = mc.font.width(clock);
        int width = prefixWidth + iconSize + gap + clockWidth;
        int captionX = Math.clamp(left, 0, Math.max(0, gui.guiWidth() - width));
        int y = top + diameter + 2;
        int color = MapColors.color().argb;
        gui.text(mc.font, prefix, captionX, y, color);
        int iconX = captionX + prefixWidth;
        drawClockFace(gui, iconX + iconSize / 2, y + 4, ticks, color);
        int clockX = iconX + iconSize + gap;
        gui.text(mc.font, clock, clockX, y, color);
    }

    private static void drawClockFace(GuiGraphicsExtractor gui, int cx, int cy, long ticks, int color) {
        int face = color == 0xff000000 ? 0xffdddddd : 0xff181818;
        for (int dy = -4; dy <= 4; dy++) {
            int halfWidth = switch (Math.abs(dy)) {
                case 4 -> 1;
                case 3 -> 2;
                case 2 -> 3;
                default -> 4;
            };
            gui.fill(cx - halfWidth, cy + dy, cx + halfWidth + 1, cy + dy + 1, color);
            if (Math.abs(dy) < 4) {
                gui.fill(cx - halfWidth + 1, cy + dy, cx + halfWidth, cy + dy + 1, face);
            }
        }
        int dialTicks = (Math.floorMod(ticks, 12000) + 6000) % 12000;
        drawHand(gui, cx, cy, dialTicks / 12000.0, 2, color);
        drawHand(gui, cx, cy, (dialTicks % 1000) / 1000.0, 3, color);
    }

    private static void drawHand(GuiGraphicsExtractor gui, int cx, int cy, double turns, int length, int color) {
        double angle = turns * 2 * Math.PI;
        double dx = Math.sin(angle);
        double dy = -Math.cos(angle);
        for (int step = 0; step <= length; step++) {
            int x = cx + (int)Math.round(step * dx);
            int y = cy + (int)Math.round(step * dy);
            gui.fill(x, y, x + 1, y + 1, color);
        }
    }

    private static void drawEntities(GuiGraphicsExtractor gui, Minecraft mc, Vec3 center,
            float partial, int px, int pz, double pixelsPerBlock, double radius, boolean showNames) {
        final int size = 8;
        final double innerRadius = radius - Math.ceil(size / Math.sqrt(2)) - 1;
        if (innerRadius <= 0) return;
        for (var entity : mc.level.entitiesForRendering()) {
            if (entity == mc.player || !(entity instanceof Mob || entity instanceof AbstractClientPlayer)
                    || !entity.isAlive()) continue;
            Vec3 pos = entity.getPosition(partial);
            double dy = pos.y() - center.y();
            if (dy < -5 || dy > 15) continue;
            double dx = (pos.x() - center.x()) * pixelsPerBlock;
            double dz = (pos.z() - center.z()) * pixelsPerBlock;
            double distanceSquared = dx * dx + dz * dz;
            if (distanceSquared > radius * radius) continue;
            // Keep the entire portrait inside the rim when its center reaches the edge.
            double inset = distanceSquared > innerRadius * innerRadius
                    ? innerRadius / Math.sqrt(distanceSquared) : 1;
            int x = px + (int)Math.round(dx * inset);
            int y = pz + (int)Math.round(dz * inset);
            int left = x - size / 2, top = y - size / 2;
            if (entity instanceof AbstractClientPlayer player) {
                PlayerFaceExtractor.extractRenderState(gui, player.getSkin().body().texturePath(),
                        left, top, size, player.isModelPartShown(PlayerModelPart.HAT), false, 0xffffffff);
                if (showNames) drawLabel(gui, mc, player.getGameProfile().name(), x, top);
            } else if (entity instanceof Mob mob) {
                // The inventory renderer normalizes model scale. Frame the front view at eye level.
                float modelScale = Math.max(0.01f, mob.getScale());
                float eyeOffset = (mob.getEyeHeight() - mob.getBbHeight() / 2) / modelScale;
                int zoom = Math.max(1, Math.round(size * modelScale / Math.max(0.2f, mob.getBbWidth())));
                InventoryScreen.extractEntityInInventoryFollowsMouse(gui, left, top, left + size,
                        top + size, zoom, eyeOffset, x, y, mob);
                if (showNames) {
                    String type = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getPath();
                    drawLabel(gui, mc, type.replace('_', ' ').toUpperCase(Locale.ROOT), x, top);
                }
            }
        }
    }

    private static void drawLabel(GuiGraphicsExtractor gui, Minecraft mc, String name, int x, int top) {
        var pose = gui.pose();
        pose.pushMatrix();
        pose.translate(x, top - 1);
        pose.scale(0.6f, 0.6f);
        gui.text(mc.font, name, -mc.font.width(name) / 2, -mc.font.lineHeight, 0xffffffff, true);
        pose.popMatrix();
    }

    private static void drawDirectionArrow(GuiGraphicsExtractor gui, int x, int y, float yaw) {
        var pose = gui.pose();
        pose.pushMatrix();
        pose.translate(x, y);
        // At zero yaw the player faces south, down on the north-up map.
        pose.rotate((float)Math.toRadians(yaw));
        int color = MapColors.color().argb;
        gui.fill(-1, 7, 1, 11, color);
        gui.fill(-4, 11, 4, 12, color);
        gui.fill(-3, 12, 3, 13, color);
        gui.fill(-2, 13, 2, 14, color);
        gui.fill(-1, 14, 1, 15, color);
        pose.popMatrix();
    }

    private float uv(double center, int edge, double pixelsPerCell, int diameter) {
        return (float)((center + (edge - diameter * 0.5) / pixelsPerCell) / tex);
    }

    private void updateTexture(Minecraft mc, double x, double z) {
        boolean newLevel = lastLevel.get() != mc.level;
        if (texture == null) {
            texture = new DynamicTexture("Minimapa", tex, tex, false);
            mc.getTextureManager().register(textureId, texture);
        }
        int cx = (int)Math.floor(x / step);
        int cz = (int)Math.floor(z / step);
        boolean relocate = newLevel || Math.abs(cx - originX - tex / 2) >= 5
                || Math.abs(cz - originZ - tex / 2) >= 5;
        long now = System.nanoTime();
        if (!relocate && now < nextRefresh) return;

        int nextX = relocate ? cx - tex / 2 : originX;
        int nextZ = relocate ? cz - tex / 2 : originZ;
        var pos = new BlockPos.MutableBlockPos();
        var image = texture.getPixels();
        boolean changed = false;
        int start = relocate ? 0 : refreshRow;
        int limit = relocate ? tex : start + 2;
        for (int row = start; row < limit; row++) {
            for (int col = 0; col < tex; col++) {
                int oldX = nextX + col - originX;
                int oldZ = nextZ + row - originZ;
                int color;
                if (relocate && !newLevel && oldX >= 0 && oldX < tex && oldZ >= 0 && oldZ < tex) {
                    color = colors[oldZ * tex + oldX];
                } else {
                    color = surface(mc.level, (nextX + col) * step, (nextZ + row) * step, pos);
                }
                int i = row * tex + col;
                if (newLevel || colors[i] != color) {
                    image.setPixel(col, row, color);
                    changed = true;
                }
                if (relocate) scratch[i] = color;
                else colors[i] = color;
            }
        }
        if (relocate) {
            int[] previous = colors;
            colors = scratch;
            scratch = previous;
            originX = nextX;
            originZ = nextZ;
            if (newLevel) lastLevel = new WeakReference<>(mc.level);
        } else {
            refreshRow = limit % tex;
        }
        nextRefresh = now + 50_000_000L;
        if (changed) texture.upload();
    }

    private static int surface(ClientLevel level, int x, int z, BlockPos.MutableBlockPos pos) {
        if (!level.hasChunk(x >> 4, z >> 4)) return EMPTY;
        int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
        for (int y = top; y >= level.getMinY(); y--) {
            pos.set(x, y, z);
            var state = level.getBlockState(pos);
            if (state.isAir()) break;
            MapColor color = state.getMapColor(level, pos);
            if (color != MapColor.NONE) return 0xff000000 | color.col;
        }
        return EMPTY;
    }
}
