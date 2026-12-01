package dev.tty7.minecraftenhancededition.client;

import dev.tty7.minecraftenhancededition.client.events.EndClientTick;
import dev.tty7.minecraftenhancededition.client.payload.JBLClientPayload;
import dev.tty7.minecraftenhancededition.client.payload.MissileClientPayload;
import net.fabricmc.api.ClientModInitializer;

public class MinecraftEnhancedEditionClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EndClientTick.register();
        JBLClientPayload.initialize();
        MissileClientPayload.initialize();
    }
}
