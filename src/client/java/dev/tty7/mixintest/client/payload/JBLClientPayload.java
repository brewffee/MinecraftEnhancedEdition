package dev.tty7.mixintest.client.payload;

import dev.tty7.mixintest.client.mixin.RealNarrator;
import dev.tty7.mixintest.payload.JBLPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

public record JBLClientPayload() implements ClientPayload {
    public static void initialize() {
        ClientPlayNetworking.registerGlobalReceiver(JBLPayload.TYPE, JBLClientPayload::execute);
    }

    public static void execute(@NotNull JBLPayload payload, ClientPlayNetworking.@NotNull Context context) {
        System.out.println("rec'd payload " + payload.message());

        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) {
            Player speaker = mc.level.getPlayerByUUID(payload.speaker());

            if (speaker != null && mc.player != null) {
                float distance = mc.player.distanceTo(speaker);

                float maxDistance = 32f;
                float attenuation = Math.max(0f, 1f - distance / maxDistance);

                if (attenuation > 0.01f) {
                    ((RealNarrator) mc.getNarrator()).mixintest$getNarrator().say(
                            /*"Parrot: " + */payload.message(),
                            payload.interrupt(),
                            attenuation
                    );
                }
            }
        }
    }
}
