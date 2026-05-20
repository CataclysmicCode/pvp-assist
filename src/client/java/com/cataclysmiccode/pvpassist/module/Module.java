package com.cataclysmiccode.pvpassist.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.Packet;
import org.lwjgl.glfw.GLFW;
import net.minecraft.client.option.KeyBinding;

public abstract class Module {
    // Globally accessible client instance for all extending modules
    protected static final MinecraftClient mc = MinecraftClient.getInstance();

    private final String name;
    private final String description;
    private final Category category;
    private final Priority priority;
    
    private boolean enabled;
    private KeyBinding keyBinding;

    public Module(String name, String description, Category category, Priority priority) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.priority = priority;
    }

    /**
     * Toggles the module's state. 
     * Calls onEnable() or onDisable() respectively.
     */
    public void toggle() {
        this.enabled = !this.enabled;
        if (this.enabled) {
            onEnable();
        } else {
            onDisable();
        }
        System.out.println("[PvpAssist Debug] ChatSpammer toggle() fired! New State: " + this.isEnabled());
    }

    /**
     * Fired when the module is turned on.
     * Override this to initialize variables or reset states.
     */
    protected void onEnable() {}

    /**
     * Fired when the module is turned off.
     * Override this to clean up, reset hotbar slots, or release locks.
     */
    protected void onDisable() {}

    /**
     * Called every client tick by the ModuleManager.
     */
    public void onTick() {}

    /**
     * Called by the ClientPlayNetworkHandler Mixin before a packet is processed.
     * @param packet The incoming packet from the server.
     */
    public void onPacketReceive(Packet<?> packet) {}

    /**
     * Called by the ClientConnection Mixin before a packet is sent.
     * @param packet The outgoing packet to the server.
     */
    public void onPacketSend(Packet<?> packet) {}

    /**
     * Crucial Utility: Always call this at the top of onTick or onPacket 
     * to prevent NullPointerExceptions when loading into a world or disconnecting.
     */
    protected boolean nullCheck() {
        return mc.player == null || mc.world == null;
    }

    // --- Enums ---

    public enum Category {
        COMBAT,   // AutoAim, CrystalAura
        UTILITY,  // AutoTotem, FastAnchor
        RENDER    // UI enhancements (if any)
    }

    public enum Priority {
        CRITICAL(3), // AutoTotem (Must override everything)
        HIGH(2),     // AutoAim
        NORMAL(1),   // FastAnchors
        LOW(0);

        private final int value;

        Priority(int value) {
            this.value = value;
        }

        public int getValue() {
            return value;
        }
    }

    // --- Getters & Setters ---

    public String getName() { return name; }
    public String getDescription() { return description; }
    public Category getCategory() { return category; }
    public Priority getPriority() { return priority; }
    
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { 
        if (this.enabled != enabled) toggle();
    }

    public KeyBinding getKeyBinding() { return keyBinding; }
    public void setKeyBinding(KeyBinding keyBinding) { this.keyBinding = keyBinding; }
}