package com.cataclysmiccode.pvpassist.mixin;

import com.cataclysmiccode.pvpassist.module.impl.ClickDelayModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.entity.Entity;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.entity.player.PlayerEntity;

@Mixin(ClientPlayNetworkHandler.class)
public class ClientPlayNetworkHandlerMixin {

    @Inject(method = "onEntityStatus", at = @At("HEAD"))
    private void onEntityStatusPacket(EntityStatusS2CPacket packet, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();

        // CRITICAL FIX: Offload the logic from the Netty thread to the Main Render thread
        mc.execute(() -> {
            // Safety guard: Ensure world and player are loaded on the main thread
            if (mc.player == null || mc.world == null) return;

            byte status = packet.getStatus();
            // Resolve the entity instance using the client-world reference safely
            Entity entity = packet.getEntity(mc.world);

            if (entity instanceof PlayerEntity && entity != mc.player) {
                // Status 3 = Death Event
                if (status == 3) {
                    ClickDelayModule.INSTANCE.onPlayerDeath(entity);
                }
            }
        });
    }

    @org.spongepowered.asm.mixin.injection.Inject(method = "onCommandSuggestions", at = @org.spongepowered.asm.mixin.injection.At("HEAD"))
    private void onCommandSuggestionsPacket(net.minecraft.network.packet.s2c.play.CommandSuggestionsS2CPacket packet, org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
        // Map the Brigadier suggestion objects down into normal string text strings
        java.util.List<String> suggestions = packet.getSuggestions().getList().stream()
                .map(suggestion -> suggestion.getText())
                .toList();
                
        // Ensure execution happens back on Minecraft's primary thread loop safely
        net.minecraft.client.MinecraftClient.getInstance().execute(() -> {
            // NOTE: Because your version uses Java Records (.name()), we use .id() here.
            // If .id() throws a compilation error, change it to .getCompletionId()
            com.cataclysmiccode.pvpassist.module.impl.TpaHereModule.INSTANCE.onSuggestionsReceived(packet.id(), suggestions);
        });
    }
}