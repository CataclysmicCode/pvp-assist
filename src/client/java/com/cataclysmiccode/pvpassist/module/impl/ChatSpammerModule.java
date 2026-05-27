package com.cataclysmiccode.pvpassist.module.impl;


import com.cataclysmiccode.pvpassist.config.PvpAssistConfig;
import com.cataclysmiccode.pvpassist.module.Module;

public class ChatSpammerModule extends Module {
    public static final ChatSpammerModule INSTANCE = new ChatSpammerModule();

    private long nextSendTime = 0;
    private int currentMessageIndex = 0;

    public ChatSpammerModule() {
        super("ChatSpammer", "Automatically cycles and broadcasts messages into public chat.", Category.RENDER, Priority.NORMAL);
    }

    @Override
    public void onTick() {
        if (nullCheck()) return;
        
        long currentTime = System.currentTimeMillis();
        
        // Check if the configured delay has elapsed
        if (currentTime >= nextSendTime) {
            sendNextMessage();
            // Schedule the next message run
            this.nextSendTime = currentTime + (PvpAssistConfig.INSTANCE.spammerDelaySeconds * 1000L);
        }
    }

    private void sendNextMessage() {
        String raw = PvpAssistConfig.INSTANCE.spammerRawMessages;
        if (raw == null || raw.trim().isEmpty()) return;

        String[] messages = raw.split("\\|");
        if (messages.length == 0) return;

        if (currentMessageIndex >= messages.length) {
            currentMessageIndex = 0;
        }

        String messageToSend = messages[currentMessageIndex].trim();

        if (!messageToSend.isEmpty()) {
            // Enforce vanilla chat character limits
            /*
            if (messageToSend.length() > 256) {
                messageToSend = messageToSend.substring(0, 256);
            }*/

            if (mc.player != null && mc.player.networkHandler != null) {
                // Dynamically route commands vs normal chat
                if (messageToSend.startsWith("/")) {
                    // Strip the leading '/' because sendChatCommand expects just the raw command string
                    String command = messageToSend.substring(1);
                    mc.player.networkHandler.sendChatCommand(command);
                } else {
                    mc.player.networkHandler.sendChatMessage(messageToSend);
                }
            }
        }

        currentMessageIndex++;
    }
    
    @Override
    public void onEnable() {
        super.onEnable();
        // Reset timers so it fires instantly when you flip the switch
        this.nextSendTime = System.currentTimeMillis();
        this.currentMessageIndex = 0;
    }
}