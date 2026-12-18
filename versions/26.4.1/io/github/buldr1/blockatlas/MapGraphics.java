package io.github.buldr1.blockatlas;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.social.EntityPortraitWidget;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;

final class MapGraphics {
    private final Identifier id;
    private final NativeImage pixels;
    private TextureResources texture;

    MapGraphics(Identifier id, int size) {
        this.id = id;
        pixels = new NativeImage(size, size, false);
    }

    NativeImage getPixels() {
        return pixels;
    }

    void upload() {
        if (texture == null) {
            texture = TextureResources.from2dImage(id::toString, pixels);
        } else {
            pixels.writeToGpuTexture(RenderSystem.getDevice().createCommandEncoder(), texture.texture());
        }
    }

    void blit(GuiGraphicsExtractor gui, int left, int top, int right, int bottom,
              float u0, float u1, float v0, float v1) {
        gui.blit(texture.textureView(), texture.sampler(), left, top, right, bottom, u0, u1, v0, v1);
    }

    void close() {
        if (texture != null) texture.close();
        pixels.close();
    }

    static void drawMob(GuiGraphicsExtractor gui, Mob mob, int left, int top, int size, int zoom, float eyeOffset) {
        var renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(mob);
        var state = renderer.createRenderState(mob, 1f);
        state.shadowPieces.clear();
        state.outlineColor = 0;
        if (state instanceof LivingEntityRenderState living) {
            living.boundingBoxWidth /= living.scale;
            living.boundingBoxHeight /= living.scale;
            living.eyeHeight /= living.scale;
            living.scale = 1f;
        }
        // Zero rotation keeps the portrait facing forward regardless of the cursor.
        EntityPortraitWidget.extractEntityInInventoryFollowsMouse(gui, left, top, left + size, top + size,
                zoom, eyeOffset, 0f, state);
    }
}
