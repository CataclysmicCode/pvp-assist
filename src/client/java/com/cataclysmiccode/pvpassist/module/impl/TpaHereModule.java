package com.cataclysmiccode.pvpassist.module.impl;

import com.cataclysmiccode.pvpassist.config.PvpAssistConfig;
import com.cataclysmiccode.pvpassist.module.Module;
import net.minecraft.network.packet.c2s.play.RequestCommandCompletionsC2SPacket;
import net.minecraft.text.Text;
import java.util.ArrayList;
import java.util.List;

public class TpaHereModule extends Module {
    public static final TpaHereModule INSTANCE = new TpaHereModule();

    private static long nextActionTime = 0;
    private static final List<String> cachedNames = new ArrayList<>();
    private static boolean waitingForPacket = false;
    private static int packetIdTracker = 1000;
    private static long packetSentTime = 0;

    public TpaHereModule() {
        super("TpaHere", "Systematically scrapes and cycles commands network-wide.", Category.RENDER, Priority.NORMAL);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.cachedNames.clear();
        this.waitingForPacket = false;
        this.nextActionTime = System.currentTimeMillis();
    }

    @Override
    public void onTick() {
        if (nullCheck() || !PvpAssistConfig.INSTANCE.tpahereEnabled) return;
        if (waitingForPacket) return;

        long currentTime = System.currentTimeMillis();
        if (currentTime < nextActionTime) return;

        if (waitingForPacket) {
            if (currentTime - packetSentTime > 3000L) { // 3000 ms = 3 seconds
                // The server ignored us! Unlock the thread so we can move on.
                mc.player.sendMessage(net.minecraft.text.Text.of("§c[TpaHere] Server ignored packet " + packetIdTracker + "! Forcing unlock..."), false);
                this.waitingForPacket = false; 
                
                // Push the next action time back safely so we don't spam the server further
                this.nextActionTime = currentTime + PvpAssistConfig.INSTANCE.tpahereDelaySeconds * 1000L;
            } else {
                return; // Still waiting politely within the 3 second window
            }
        }

        // STATE 1: Processing found names
        if (!cachedNames.isEmpty()) {
            String target = cachedNames.remove(0);
            
            // Debug the action
            mc.player.sendMessage(Text.of("§d[TpaHere Action] Sending /tpahere to: §5" + target), false);
            
            mc.player.networkHandler.sendChatCommand("tpahere " + target);
            this.nextActionTime = currentTime + (PvpAssistConfig.INSTANCE.tpahereDelaySeconds * 1000L);
            return;
        }

        // STATE 2: Requesting next alphabet segment
        requestNextChunk();
        
        String current = PvpAssistConfig.INSTANCE.tpahereCurrentPrefix;
        if (current == null || current.length() != 3) current = "aaa"; 
        PvpAssistConfig.INSTANCE.tpahereCurrentPrefix = incrementPrefix(current);
        
        this.nextActionTime = currentTime + PvpAssistConfig.INSTANCE.tpahereScanDelayMs; 
    }

    private void requestNextChunk() {
        if (mc.player == null || mc.player.networkHandler == null) return;

        this.waitingForPacket = true;
        this.packetIdTracker++;

        String prefixToQuery = PvpAssistConfig.INSTANCE.tpahereCurrentPrefix;
        packetSentTime = System.currentTimeMillis();

        mc.player.networkHandler.sendPacket(new RequestCommandCompletionsC2SPacket(packetIdTracker, "/msg " + prefixToQuery));
    }

    public void onSuggestionsReceived(int id, List<String> names) {
        if (!PvpAssistConfig.INSTANCE.tpahereEnabled) return;

        // Mismatched ID protection
        if (id != this.packetIdTracker) return;

        this.waitingForPacket = false; // Release the thread lock
        
        if (names != null && !names.isEmpty()) {
            for (String name : names) {
                if (!name.startsWith("/") && !name.equals(mc.player.getName().getString())) {
                    this.cachedNames.add(name);
                }
            }
        }
    }

    private String incrementPrefix(String prefix) {
        char[] chars = prefix.toCharArray();
        for (int i = chars.length - 1; i >= 0; i--) {
            if (chars[i] < 'z') {
                chars[i]++;
                return new String(chars);
            }
            chars[i] = 'a';
        }
        return "aaa";
    }
}