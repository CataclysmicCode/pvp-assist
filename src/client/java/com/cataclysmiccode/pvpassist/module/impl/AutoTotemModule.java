package com.cataclysmiccode.pvpassist.module.impl;

import com.cataclysmiccode.pvpassist.config.PvpAssistConfig;
import com.cataclysmiccode.pvpassist.module.Module;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import org.lwjgl.glfw.GLFW;
import java.util.Random;

public class AutoTotemModule extends Module {

    private enum State { IDLE, INIT, REACTION, OPEN_GUI, HOVER, SWAP, CLOSE_GUI, RESTORE, PASSIVE_FILL }
    
    private State currentState = State.IDLE;
    private final Random random = new Random();
    private long nextActionTime = 0;
    private int savedSlot = -1;
    private int targetSlotId = -1;

    public static boolean manualOpen = false;
    public static boolean isExecuting = false;
    public static boolean isClosing = false;

    public AutoTotemModule() {
        super("AutoTotem", "HT2 Speed Ghost Retotemer", Category.UTILITY, Priority.CRITICAL);
        this.setEnabled(true);
    }

    private int getSafetySlot() {
        return PvpAssistConfig.INSTANCE.safetySlot;
    }

    @Override
    public void onTick() {
        if (nullCheck() || !PvpAssistConfig.INSTANCE.autoTotemEnabled) return;

        // --- MANUAL INVENTORY DETECTION ---
        // If the player opens their inventory and we are doing nothing, start a passive fill
        if (mc.currentScreen instanceof InventoryScreen && currentState == State.IDLE) {
            if (needsToSwap()) {
                manualOpen = true;
                currentState = State.PASSIVE_FILL;
            }
        }

        if (currentState == State.IDLE) return;
        
        // Safety: If the screen is closed but we aren't done, reset (unless we are in INIT/OPEN)
        if (currentState.name().startsWith("GUI_") && currentState != State.INIT && 
            currentState != State.OPEN_GUI && !(mc.currentScreen instanceof InventoryScreen)) {
            resetFSM();
            return;
        }

        if (System.currentTimeMillis() < nextActionTime) return;

        switch (currentState) {
            case INIT -> {
                isExecuting = true;
                manualOpen = false;
                savedSlot = mc.player.getInventory().selectedSlot;
                
                setDelay(PvpAssistConfig.INSTANCE.reactionMin, PvpAssistConfig.INSTANCE.reactionMax); 
                currentState = State.REACTION;
            }

            case REACTION -> {
                mc.player.getInventory().selectedSlot = getSafetySlot();
                
                setDelay(PvpAssistConfig.INSTANCE.inventoryMin, PvpAssistConfig.INSTANCE.inventoryMax);
                currentState = State.OPEN_GUI;
            }

            case OPEN_GUI -> {
                mc.execute(() -> mc.setScreen(new InventoryScreen(mc.player)));
                
                setDelay(PvpAssistConfig.INSTANCE.hoverMin, PvpAssistConfig.INSTANCE.hoverMax); 
                currentState = State.HOVER;
            }

            case PASSIVE_FILL, HOVER -> {
                if (needsToSwap()) {
                    targetSlotId = findRandomTotemSlot();
                    if (targetSlotId != -1) {
                        moveMouseToSlot(targetSlotId);
                        
                        setDelay(PvpAssistConfig.INSTANCE.swapMin, PvpAssistConfig.INSTANCE.swapMax); 
                        currentState = State.SWAP;
                    } else {
                        finishRefill();
                    }
                } else {
                    finishRefill();
                }
            }

            case SWAP -> {
                executeKeybindSwap(targetSlotId);
                
                setDelay(PvpAssistConfig.INSTANCE.restockMin, PvpAssistConfig.INSTANCE.restockMax); 
                currentState = manualOpen ? State.PASSIVE_FILL : State.HOVER; 
            }

            case CLOSE_GUI -> {
                isClosing = true;
                mc.execute(() -> { if (mc.player != null) mc.player.closeHandledScreen(); });

                setDelay(PvpAssistConfig.INSTANCE.restoreMin, PvpAssistConfig.INSTANCE.restoreMax);
                currentState = State.RESTORE;
            }

            case RESTORE -> {
                if (savedSlot != -1) {
                    mc.player.getInventory().selectedSlot = savedSlot;
                    mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(savedSlot));
                }
                resetFSM();
            }
        }
    }

    private void finishRefill() {
        if (manualOpen) {
            currentState = State.IDLE; // Just stop, leave inventory open
            manualOpen = false;
        } else {
            currentState = State.CLOSE_GUI;
        }
    }

    private int findRandomTotemSlot() {
        java.util.List<Integer> totemSlots = new java.util.ArrayList<>();
        
        for (int i = 0; i < 36; i++) {
            if (i == getSafetySlot()) continue;
            if (mc.player.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) {
                totemSlots.add(i);
            }
        }

        if (totemSlots.isEmpty()) return -1;
        
        // Pick a random index from our list of found totems
        return totemSlots.get(random.nextInt(totemSlots.size()));
    }

    @Override
    public void onPacketReceive(Packet<?> packet) {
        if (nullCheck()) return;

        if (packet instanceof EntityStatusS2CPacket statusPacket && statusPacket.getStatus() == 35) {
            if (statusPacket.getEntity(mc.world) == mc.player) {
                currentState = State.INIT;
            }
        }
    }

    public static boolean shouldBlockInput() {
        return isExecuting && !manualOpen && !isClosing;
    }

    private void executeKeybindSwap(int totemSlot) {
        int handlerSlot = totemSlot < 9 ? totemSlot + 36 : totemSlot;
        int syncId = mc.player.playerScreenHandler.syncId;
        if (!mc.player.getStackInHand(Hand.OFF_HAND).isOf(Items.TOTEM_OF_UNDYING)) {
            mc.interactionManager.clickSlot(syncId, handlerSlot, 40, SlotActionType.SWAP, mc.player);
        } else if (!mc.player.getInventory().getStack(getSafetySlot()).isOf(Items.TOTEM_OF_UNDYING)) {
            mc.interactionManager.clickSlot(syncId, handlerSlot, getSafetySlot(), SlotActionType.SWAP, mc.player);
        }
    }

    private void moveMouseToSlot(int totemSlot) {
        if (!(mc.currentScreen instanceof InventoryScreen gui)) return;
        int handlerIndex = totemSlot < 9 ? totemSlot + 36 : totemSlot;
        Slot slot = gui.getScreenHandler().getSlot(handlerIndex);
        double slotX = ((mc.getWindow().getScaledWidth() - 176) / 2.0) + slot.x + 8;
        double slotY = ((mc.getWindow().getScaledHeight() - 166) / 2.0) + slot.y + 8;
        long handle = mc.getWindow().getHandle();
        GLFW.glfwSetCursorPos(handle, slotX * (mc.getWindow().getWidth() / (double)mc.getWindow().getScaledWidth()), 
                                   slotY * (mc.getWindow().getHeight() / (double)mc.getWindow().getScaledHeight()));
    }

    private boolean needsToSwap() {
        boolean offhandNeeds = !mc.player.getStackInHand(Hand.OFF_HAND).isOf(Items.TOTEM_OF_UNDYING);
        boolean safetyNeeds = !mc.player.getInventory().getStack(getSafetySlot()).isOf(Items.TOTEM_OF_UNDYING);
        return (offhandNeeds || safetyNeeds) && findTotemExcludingHands() != -1;
    }

    private int findTotemExcludingHands() {
        for (int i = 0; i < 36; i++) {
            if (i == getSafetySlot()) continue;
            if (mc.player.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) return i;
        }
        return -1;
    }

    private void setDelay(int min, int max) {
        this.nextActionTime = System.currentTimeMillis() + (min + random.nextInt(max - min + 1));
    }

    private void resetFSM() {
        currentState = State.IDLE;
        isExecuting = false;
        manualOpen = false;
        isClosing = false; // Reset the flag
        targetSlotId = -1;
    }
}
