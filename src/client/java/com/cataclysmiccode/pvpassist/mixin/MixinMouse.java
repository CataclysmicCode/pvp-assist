package com.cataclysmiccode.pvpassist.mixin;

import com.cataclysmiccode.pvpassist.module.impl.AutoTotemModule;
import net.minecraft.client.Mouse;
import net.minecraft.client.input.MouseInput; // New Import
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MixinMouse {
    // Note the changed parameters: MouseInput replaces the separate button/mods ints
    @Inject(method = "onMouseButton", at = @At("HEAD"), cancellable = true)
    private void onMouseButton(long window, MouseInput input, int action, CallbackInfo ci) {
        if (AutoTotemModule.shouldBlockInput()) {
            ci.cancel();
        }
    }
}