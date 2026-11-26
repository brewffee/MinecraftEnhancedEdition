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

        InventoryPayload.register(PayloadDirection.SERVER);
        InventoryPayload.initialize();

        TreasurePayload.register(PayloadDirection.SERVER);
        TreasurePayload.initialize();

        ShitPayload.register(PayloadDirection.SERVER);
        ShitPayload.initialize();

        SmartPayload.register(PayloadDirection.SERVER);

        SmartPayload.initialize();

        JBLPayload.register(PayloadDirection.BOTH);
        JBLPayload.initialize();
    }
}
