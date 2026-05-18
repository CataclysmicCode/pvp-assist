package com.cataclysmiccode.pvpassist.mixin;

import com.cataclysmiccode.pvpassist.module.impl.AutoTotemModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public class MixinMinecraftClient {

    /**
     * Prevents the GUI from closing programmatically.
     * This is essential for preventing ESC or other mods from killing the inventory 
     * before the AutoTotem loop reaches the State.CLOSE_GUI phase.
     */
    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void onSetScreen(Screen screen, CallbackInfo ci) {
        // If the mod is working and something tries to close the screen (screen == null), block it.
        if (AutoTotemModule.shouldBlockInput() && screen == null) {
            ci.cancel();
        }
    }
}