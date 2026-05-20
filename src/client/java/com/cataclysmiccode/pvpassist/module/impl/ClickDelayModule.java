package com.cataclysmiccode.pvpassist.module.impl;

import com.cataclysmiccode.pvpassist.config.PvpAssistConfig;
import com.cataclysmiccode.pvpassist.module.Module;
import net.minecraft.client.network.AbstractClientPlayerEntity;

public class ClickDelayModule extends Module {
    public static final ClickDelayModule INSTANCE = new ClickDelayModule();
    
    private long blockUntilTime = 0;

    public ClickDelayModule() {
        super("AntiClick", "Stops accidental clicks after a nearby player dies.", Category.COMBAT, Priority.NORMAL);
    }

    @Override
    public void onTick() {
        // We don't need to do anything every tick anymore!
    }

    /**
     * Called instantly by EntityMixin the millisecond a death packet is received.
     */
    public void onPlayerDeath(net.minecraft.entity.Entity deadPlayer) {
        if (mc.player == null) return;

        // If it prints the line above but doesn't block clicks, your config toggle is set to FALSE
        if (!PvpAssistConfig.INSTANCE.clickDelayEnabled) return;

        double distanceSq = mc.player.squaredDistanceTo(deadPlayer);
        double radiusSq = Math.pow(PvpAssistConfig.INSTANCE.clickDelayRadius, 2);
        
        if (distanceSq <= radiusSq) {
            mc.player.sendMessage(net.minecraft.text.Text.literal("§a[AntiClick] CLICK LOCK ACTIVATED!"), false);
            triggerDelay();
        }
    }

    private void triggerDelay() {
        blockUntilTime = System.currentTimeMillis() + PvpAssistConfig.INSTANCE.clickDelayDurationMs;
        
        // Force Minecraft to instantly release the attack/use states
        if (mc.options != null) {
            mc.options.attackKey.setPressed(false);
            mc.options.useKey.setPressed(false);
        }
    }

    public boolean shouldBlockClicks() {
        return PvpAssistConfig.INSTANCE.clickDelayEnabled && System.currentTimeMillis() < blockUntilTime;
    }
}