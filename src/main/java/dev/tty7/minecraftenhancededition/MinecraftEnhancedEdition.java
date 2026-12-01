package dev.tty7.minecraftenhancededition;

import dev.tty7.minecraftenhancededition.events.EndServerTick;
import dev.tty7.minecraftenhancededition.events.EntityLoad;
import dev.tty7.minecraftenhancededition.events.PlayerJoin;
import dev.tty7.minecraftenhancededition.events.ServerStarted;
import dev.tty7.minecraftenhancededition.payload.*;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MinecraftEnhancedEdition implements ModInitializer {
    public static final String MOD_NAME = "Minecraft: Enhanced Edition";
    public static final String MOD_ID = "minecraft_enhanced_edition";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("FUCL!");

        PlayerJoin.register();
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
