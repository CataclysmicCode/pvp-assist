package com.cataclysmiccode.pvpassist.mixin;

import com.cataclysmiccode.pvpassist.PvpAssistClient;
import io.netty.channel.ChannelHandlerContext;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientConnection.class)
public class MixinClientConnection {

    @Inject(method = "channelRead0*", at = @At("HEAD"))
    private void interceptPackets(ChannelHandlerContext channelHandlerContext, Packet<?> packet, CallbackInfo ci) {
        // Ensure the game has loaded your modules
        if (PvpAssistClient.moduleManager != null) {
            
            // Route the packet to every enabled module
            PvpAssistClient.moduleManager.getModules().forEach(module -> {
                if (module.isEnabled()) {
                    module.onPacketReceive(packet);
                }
            });
            
        }
    }
}