package com.cataclysmiccode.pvpassist.input;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class KeyInputHandler {
    public static KeyBinding anchorKey;
    public static KeyBinding maceKey;
    public static KeyBinding crystalKey;

    public static void register() {
        anchorKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.pvpassist.anchor", 
            InputUtil.Type.KEYSYM, 
            GLFW.GLFW_KEY_B, 
            KeyBinding.Category.MISC
        ));
    }
}