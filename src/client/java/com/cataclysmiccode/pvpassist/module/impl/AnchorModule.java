package com.cataclysmiccode.pvpassist.module.impl;

import com.cataclysmiccode.pvpassist.config.PvpAssistConfig;
import com.cataclysmiccode.pvpassist.input.KeyInputHandler;
import com.cataclysmiccode.pvpassist.module.Module;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;

public class AnchorModule extends Module {
    public static final AnchorModule INSTANCE = new AnchorModule();

    private State currentState = State.IDLE;
    private long nextActionTime = 0;
    private boolean isExecuting = false;

    private enum State {
        IDLE, 
        SWAP_TO_ANCHOR, PLACE_ANCHOR, 
        SWAP_TO_GLOWSTONE, CHARGE_ANCHOR, 
        SWAP_TO_SAFETY, EXPLODE_ANCHOR
    }

    public AnchorModule() {
        super("FastAnchor", "Automatically places and explodes anchors.", Category.UTILITY, Priority.NORMAL);
        this.setKeyBinding(KeyInputHandler.anchorKey);
    }

    @Override
    public void onTick() {
        if (nullCheck()) return;

        // 1. Live Target Check
        // We get a fresh hit result every tick to respect player movement
        HitResult hit = mc.crosshairTarget;
        if (hit == null || hit.getType() != HitResult.Type.BLOCK) {
            if (isExecuting) resetInternalState();
            return;
        }

        BlockHitResult bhr = (BlockHitResult) hit;

        // 2. Initialization: Determine what needs to be done based on current crosshair
        if (!isExecuting) {
            isExecuting = true;
            BlockState targetState = mc.world.getBlockState(bhr.getBlockPos());
            
            if (targetState.isOf(Blocks.RESPAWN_ANCHOR)) {
                int charges = targetState.get(RespawnAnchorBlock.CHARGES);
                // If it's already an anchor, skip placing and go to charge or explode
                currentState = (charges == 0) ? State.SWAP_TO_GLOWSTONE : State.SWAP_TO_SAFETY;
            } else {
                currentState = State.SWAP_TO_ANCHOR;
            }
        }

        // 3. Delay enforcement
        if (System.currentTimeMillis() < nextActionTime) return;

        // 4. The FSM Loop
        switch (currentState) {
            case SWAP_TO_ANCHOR -> {
                if (mc.player.getInventory().getStack(PvpAssistConfig.INSTANCE.anchorSlot).getItem() != Items.RESPAWN_ANCHOR) {
                    resetInternalState();
                    return;
                }
                sendSlotPacket(PvpAssistConfig.INSTANCE.anchorSlot); // Slot 1
                setDelay(PvpAssistConfig.INSTANCE.anchorSwapDelay);
                currentState = State.PLACE_ANCHOR;
            }
            case PLACE_ANCHOR -> {
                sendInteractPacket(bhr);
                setDelay(PvpAssistConfig.INSTANCE.anchorPlaceDelay);
                currentState = State.SWAP_TO_GLOWSTONE;
            }
            case SWAP_TO_GLOWSTONE -> {
                if (mc.player.getInventory().getStack(PvpAssistConfig.INSTANCE.glowstoneSlot).getItem() != Items.GLOWSTONE) {
                    resetInternalState();
                    return;
                }
                sendSlotPacket(PvpAssistConfig.INSTANCE.glowstoneSlot); // Slot 3
                setDelay(PvpAssistConfig.INSTANCE.glowstoneSwapDelay);
                currentState = State.CHARGE_ANCHOR;
            }
            case CHARGE_ANCHOR -> {
                sendInteractPacket(bhr);
                setDelay(PvpAssistConfig.INSTANCE.glowstoneChargeDelay);
                currentState = State.SWAP_TO_SAFETY;
            }
            case SWAP_TO_SAFETY -> {
                // Defensive swap: Hold totem before the boom
                sendSlotPacket(PvpAssistConfig.INSTANCE.safetySlot);
                setDelay(PvpAssistConfig.INSTANCE.explodeSwapDelay);
                currentState = State.EXPLODE_ANCHOR;
            }
            case EXPLODE_ANCHOR -> {
                sendInteractPacket(bhr);
                setDelay(PvpAssistConfig.INSTANCE.explodeDelay);
                // Reset so the next tick can evaluate the next action/target
                resetInternalState();
            }
            default -> {}
        }
    }

    @Override
    protected void onDisable() {
        // Just kill the logic. No slot restoration as requested.
        resetInternalState();
    }

    private void resetInternalState() {
        isExecuting = false;
        currentState = State.IDLE;
    }

    private void sendSlotPacket(int slot) {
        if (mc.player == null || mc.getNetworkHandler() == null) return;
        mc.player.getInventory().selectedSlot = slot;
        mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(slot));
    }

    private void sendInteractPacket(BlockHitResult bhr) {
        if (mc.player == null || mc.interactionManager == null) return;

        // interactBlock returns an ActionResult (SUCCESS, CONSUME, PASS, FAIL)
        var result = mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, bhr);
        
        // Only swing the arm if the game actually considers the action valid
        if (result.isAccepted()) {
            mc.player.swingHand(Hand.MAIN_HAND);
        }
    }

    private void setDelay(int ms) {
        nextActionTime = System.currentTimeMillis() + ms;
    }
}