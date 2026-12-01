package dev.tty7.minecraftenhancededition.client.payload;

import dev.tty7.minecraftenhancededition.client.mixin.RealNarrator;
import dev.tty7.minecraftenhancededition.payload.JBLPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

import static dev.tty7.minecraftenhancededition.MinecraftEnhancedEdition.LOGGER;

public class JBLClientPayload {
    public static void initialize() {
        ClientPlayNetworking.registerGlobalReceiver(JBLPayload.TYPE, JBLClientPayload::execute);
    }

    public static void execute(@NotNull JBLPayload payload, ClientPlayNetworking.@NotNull Context context) {
        LOGGER.debug("rec'd payload {}", payload.message());

        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) {
            Player speaker = mc.level.getPlayerByUUID(payload.speaker());

            if (speaker != null && mc.player != null) {
                float distance = mc.player.distanceTo(speaker);

                float attenuation = Math.max(0, 1 - distance / JBLPayload.MAX_DISTANCE);

                if (attenuation > 0.01) {
                    ((RealNarrator) mc.getNarrator()).mee$getNarrator().say(
                        payload.message(),
                        payload.interrupt(),
                        attenuation
                    );
                }
            }
        }
    }
}
