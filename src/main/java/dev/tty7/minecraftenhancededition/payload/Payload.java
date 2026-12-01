package dev.tty7.minecraftenhancededition.payload;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public interface Payload extends CustomPacketPayload {
    static void register(@NotNull Payload.Direction dir) {}

    void executeServer(ServerPlayNetworking.@NotNull Context context);

    enum Direction {
        CLIENT(1),
        SERVER(2),
        BOTH(3);

        public final int mask;

        Direction(int mask) {
            this.mask = mask;
        }

        @Contract(pure = true)
        public boolean has(@NotNull Direction direction) {
            return (mask & direction.mask) != 0;
        }
    }
}
