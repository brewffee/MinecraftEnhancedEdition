package dev.tty7.minecraftenhancededition.events;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.gamerules.GameRules;
import org.jetbrains.annotations.NotNull;

public class ServerStarted {
    public static void register() {
        ServerLifecycleEvents.SERVER_STARTED.register(ServerStarted::execute);
    }

    public static void execute(@NotNull MinecraftServer server) {
        server.getGameRules().set(GameRules.IMMEDIATE_RESPAWN, true, server);
    }
}
