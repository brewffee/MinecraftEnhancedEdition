package dev.tty7.mixintest.client.payload;

import dev.tty7.mixintest.payload.Payload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import org.jetbrains.annotations.NotNull;

public interface ClientPayload {
    static void initialize() {}

    static <T extends Payload> void execute(T payload, ClientPlayNetworking.@NotNull Context context) {};
}
