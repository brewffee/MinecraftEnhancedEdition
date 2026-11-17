package dev.tty7.mixintest.payload;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jetbrains.annotations.NotNull;

public interface Payload extends CustomPacketPayload {
    static void initialize() {}

    static void register(@NotNull PayloadDirection dir) {}

    void executeServer(ServerPlayNetworking.@NotNull Context context);
}
