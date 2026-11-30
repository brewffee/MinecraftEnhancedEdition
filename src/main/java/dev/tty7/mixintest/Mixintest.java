package dev.tty7.mixintest;

import dev.tty7.mixintest.events.EndServerTick;
import dev.tty7.mixintest.events.EntityLoad;
import dev.tty7.mixintest.events.ServerStarted;
import dev.tty7.mixintest.payload.*;
import net.fabricmc.api.ModInitializer;

public class Mixintest implements ModInitializer {
    @Override
    public void onInitialize() {
        System.out.println("FUCL!");

        // todo: registry instead
        EndServerTick.register();
        EntityLoad.register();
        ServerStarted.register();

        InventoryPayload.register(Payload.Direction.SERVER);
        TreasurePayload.register(Payload.Direction.SERVER);
        ShitPayload.register(Payload.Direction.SERVER);
        SmartPayload.register(Payload.Direction.SERVER);
        JBLPayload.register(Payload.Direction.BOTH);
        MissilePayload.register(Payload.Direction.CLIENT);
    }
}
