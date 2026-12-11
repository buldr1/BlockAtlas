package io.github.buldr1.blockatlas.mixin;

import io.github.buldr1.blockatlas.LocationOverlay;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelExtractor.class)
abstract class LevelExtractorMixin {
    @Shadow @Final private LevelRenderState levelRenderState;

    // Sodium replaces block-entity collection. Append after the caller returns from that pass.
    @Inject(method = "extract", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lnet/minecraft/client/renderer/extract/LevelExtractor;extractVisibleBlockEntities(Lnet/minecraft/client/Camera;FLnet/minecraft/client/renderer/state/level/LevelRenderState;)V"))
    private void blockatlas$extractBeams(DeltaTracker delta, Camera camera, float partialTick, CallbackInfo info) {
        LocationOverlay.extractBeams(partialTick, levelRenderState);
    }
}
