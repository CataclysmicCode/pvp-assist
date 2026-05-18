package com.cataclysmiccode.pvpassist.mixin;

import com.cataclysmiccode.pvpassist.module.impl.AutoTotemModule;
import net.minecraft.client.Keyboard;
import net.minecraft.client.input.KeyInput; // New Import
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Keyboard.class)
public class MixinKeyboard {

    /**
     * Blocks raw keyboard input signals in 1.21.4+.
     * Expected signature: (long window, int key, KeyInput input, CallbackInfo ci)
     */
    @Inject(method = "onKey", at = @At("HEAD"), cancellable = true)
    private void onKey(long window, int key, KeyInput input, CallbackInfo ci) {
        if (AutoTotemModule.shouldBlockInput()) {
            ci.cancel();
        }
    }
}