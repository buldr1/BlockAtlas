package io.github.buldr1.blockatlas.mixin;

import io.github.buldr1.blockatlas.SurfaceMap;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import com.mojang.blaze3d.platform.InputConstants;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
abstract class KeyboardMixin {
    @Inject(method = "keyPress", at = @At("HEAD"))
    private void minimapa$toggle(long window, int action, KeyEvent key, CallbackInfo info) {
        if (action != InputConstants.PRESS || key.key() != InputConstants.KEY_M || (key.modifiers() & 15) != 0) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.gui.screen() == null && mc.gui.overlay() == null) {
            SurfaceMap.toggleExpanded(mc.level);
        }
    }
}
