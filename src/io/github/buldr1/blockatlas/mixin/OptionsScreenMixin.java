package io.github.buldr1.blockatlas.mixin;

import io.github.buldr1.blockatlas.BlockAtlasOptionsScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(OptionsScreen.class)
abstract class OptionsScreenMixin {
    @ModifyArg(method = "init", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/layouts/HeaderAndFooterLayout;addToContents(Lnet/minecraft/client/gui/layouts/LayoutElement;)Lnet/minecraft/client/gui/layouts/LayoutElement;"), index = 0)
    private LayoutElement blockatlas$addOptions(LayoutElement contents) {
        var parent = (OptionsScreen)(Object)this;
        var client = Minecraft.getInstance();
        var button = Button.builder(BlockAtlasOptionsScreen.TITLE,
                clicked -> client.gui.setScreen(new BlockAtlasOptionsScreen(parent, client.options)))
                .width(150).build();
        ((GridLayout)contents).addChild(button, 5, 0);
        return contents;
    }
}
