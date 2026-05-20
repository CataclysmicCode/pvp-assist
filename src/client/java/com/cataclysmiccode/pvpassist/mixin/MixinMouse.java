package com.cataclysmiccode.pvpassist.mixin;

import com.cataclysmiccode.pvpassist.module.impl.AutoTotemModule;
import com.cataclysmiccode.pvpassist.module.impl.ClickDelayModule;
import net.minecraft.client.Mouse;
import net.minecraft.client.input.MouseInput; 
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MixinMouse {
    
    @Inject(method = "onMouseButton", at = @At("HEAD"), cancellable = true)
    private void onMouseButton(long window, MouseInput input, int action, CallbackInfo ci) {
        // GLFW Action Codes: 1 = Press, 0 = Release
        // Only block if the player is attempting a NEW press action
        if (action == 1) { 
            if (AutoTotemModule.shouldBlockInput() || ClickDelayModule.INSTANCE.shouldBlockClicks()) {
                ci.cancel();
            }
        }
    }
}