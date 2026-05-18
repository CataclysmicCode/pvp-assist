package com.cataclysmiccode.pvpassist;

import com.cataclysmiccode.pvpassist.config.PvpAssistConfig;
import com.cataclysmiccode.pvpassist.input.KeyInputHandler;
import com.cataclysmiccode.pvpassist.module.ModuleManager;
import com.cataclysmiccode.pvpassist.module.Module;
import com.cataclysmiccode.pvpassist.module.impl.AutoTotemModule;
import net.minecraft.client.option.KeyBinding;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import org.lwjgl.glfw.GLFW;

public class PvpAssistClient implements ClientModInitializer {

    public static ModuleManager moduleManager; // The manager now lives here
    private boolean wasKeyPressed = false;

    @Override
    public void onInitializeClient() {
        
        PvpAssistConfig.load();
        KeyInputHandler.register();
        moduleManager = new ModuleManager();
        
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) return;

            // 1. Get the AutoTotem module to check priority
            // Assuming you have a way to find it, or use your manager:
            Module totem = moduleManager.getModuleByName("AutoTotem");
            boolean totemExecuting = (totem instanceof AutoTotemModule atm) && atm.isExecuting;

            moduleManager.getModules().forEach(module -> {
                KeyBinding kb = module.getKeyBinding();
                
                if (kb != null) {
                    // Priority Check: If totem is working, we force everything else OFF
                    if (totemExecuting && module != totem) {
                        if (module.isEnabled()) module.setEnabled(false);
                        return;
                    }

                    // Logic for "Hold to Enable" modules (like Anchors)
                    if (kb.isPressed()) {
                        if (!module.isEnabled()) module.setEnabled(true);
                    } else {
                        if (module.isEnabled()) module.setEnabled(false);
                    }
                }

                // Only tick if the module is enabled
                if (module.isEnabled()) {
                    module.onTick();
                }
            });
        });

    }
}