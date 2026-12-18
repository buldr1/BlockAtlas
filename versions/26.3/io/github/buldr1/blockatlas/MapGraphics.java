package io.github.buldr1.blockatlas;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;

final class MapGraphics {
    private final Identifier id;
    private final DynamicTexture texture;

    MapGraphics(Identifier id, int size) {
        this.id = id;
        texture = new DynamicTexture("Minimapa", size, size, false);
        Minecraft.getInstance().getTextureManager().register(id, texture);
    }

    NativeImage getPixels() {
        return texture.getPixels();
    }

    void upload() {
        texture.upload();
    }

    void blit(GuiGraphicsExtractor gui, int left, int top, int right, int bottom,
              float u0, float u1, float v0, float v1) {
        gui.blit(id, left, top, right, bottom, u0, u1, v0, v1);
    }

    void close() {
        Minecraft.getInstance().getTextureManager().release(id);
    }

    static void drawMob(GuiGraphicsExtractor gui, Mob mob, int left, int top, int size, int zoom, float eyeOffset) {
        InventoryScreen.extractEntityInInventoryFollowsMouse(gui, left, top, left + size, top + size,
                zoom, eyeOffset, left + size / 2, top + size / 2, mob);
    }
}
