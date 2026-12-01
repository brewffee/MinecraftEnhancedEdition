package dev.tty7.minecraftenhancededition.client.payload;

import dev.tty7.minecraftenhancededition.client.events.EndClientTick;
import dev.tty7.minecraftenhancededition.payload.MissilePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.NotNull;

public class MissileClientPayload {
    public static void initialize() {
        ClientPlayNetworking.registerGlobalReceiver(MissilePayload.TYPE, MissileClientPayload::execute);
    }

    public static void execute(@NotNull MissilePayload payload, ClientPlayNetworking.@NotNull Context context) {
        if (Minecraft.getInstance().player != null) {
            EndClientTick.trackMissile(payload.arrow());
        }
    }
}