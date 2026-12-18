package io.github.buldr1.blockatlas.mixin;

import io.github.buldr1.blockatlas.SurfaceMap;
import io.github.buldr1.blockatlas.LocationOverlay;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
abstract class HudMixin {
    @Shadow public abstract boolean isHidden();

    @Inject(method = "onDisconnected", at = @At("HEAD"))
    private void blockatlas$releaseMaps(CallbackInfo info) {
        SurfaceMap.releaseTextures();
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void minimapa$draw(GuiGraphicsExtractor graphics, DeltaTracker delta, CallbackInfo info) {
        if (isHidden()) return;
        LocationOverlay.drawLabels(graphics, delta);
        SurfaceMap.draw(graphics, delta);
    }
}

