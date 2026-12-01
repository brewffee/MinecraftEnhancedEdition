package dev.tty7.minecraftenhancededition.events;

import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.jetbrains.annotations.NotNull;

public class PlayerJoin {
    public static void register() {
        ServerPlayConnectionEvents.JOIN.register(PlayerJoin::execute);
    }

    private static void execute(@NotNull ServerGamePacketListenerImpl serverGamePacketListener, PacketSender packetSender, MinecraftServer minecraftServer) {
        serverGamePacketListener.player.removeTag("about_to_be_chill_as_fuck");
        serverGamePacketListener.player.removeTag("cold_as_ice");
    }
}

