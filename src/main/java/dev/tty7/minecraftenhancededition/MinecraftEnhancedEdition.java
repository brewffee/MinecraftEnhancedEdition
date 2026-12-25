package dev.tty7.minecraftenhancededition;

import dev.tty7.minecraftenhancededition.events.*;
import dev.tty7.minecraftenhancededition.payload.*;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MinecraftEnhancedEdition implements ModInitializer {
    public static final String MOD_NAME = "Minecraft: Enhanced Edition";
    public static final String MOD_ID = "minecraft_enhanced_edition";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);

    @Override
    public void onInitialize() {
        LOGGER.info("FUCL!");

        PlayerJoin.register();
        EndServerTick.register();
        EntityLoad.register();
        ServerStarted.register();
        ModifyItemComponents.register();

        InventoryPayload.register();
        TreasurePayload.register();
        ShitPayload.register();
        SmartPayload.register();
        JBLPayload.register();
        MissilePayload.register();
    }
}
