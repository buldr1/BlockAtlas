package br.lucas.minimapa.mixin;

import br.lucas.minimapa.SurfaceMap;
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

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void minimapa$draw(GuiGraphicsExtractor graphics, DeltaTracker delta, CallbackInfo info) {
        if (!isHidden()) SurfaceMap.draw(graphics, delta);
    }
}

