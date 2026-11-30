package dev.tty7.mixintest.client;

import dev.tty7.mixintest.client.events.EndClientTick;
import dev.tty7.mixintest.client.payload.JBLClientPayload;
import dev.tty7.mixintest.client.payload.MissileClientPayload;
import net.fabricmc.api.ClientModInitializer;

public class MixintestClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EndClientTick.register();
        JBLClientPayload.initialize();
        MissileClientPayload.initialize();
    }
}
