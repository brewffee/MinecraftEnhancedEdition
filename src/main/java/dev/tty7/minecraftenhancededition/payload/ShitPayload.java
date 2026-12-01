package dev.tty7.minecraftenhancededition.payload;

import dev.tty7.minecraftenhancededition.util.Util;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;

public record ShitPayload() implements Payload {
    public static final Type<@NotNull ShitPayload> TYPE = new Type<>(Util.id("shit"));

    public static final StreamCodec<@NotNull RegistryFriendlyByteBuf, @NotNull ShitPayload> CODEC = StreamCodec.unit(new ShitPayload());

    @Override
    public @NotNull Type<? extends @NotNull CustomPacketPayload> type() {
        return TYPE;
    }

    public static void register(@NotNull Payload.Direction dir) {
        if (dir.has(Payload.Direction.SERVER)) PayloadTypeRegistry.serverboundPlay().register(TYPE, CODEC);
        if (dir.has(Payload.Direction.CLIENT)) PayloadTypeRegistry.clientboundPlay().register(TYPE, CODEC);
        
        ServerPlayNetworking.registerGlobalReceiver(ShitPayload.TYPE, ShitPayload::executeServer);
    }

    @Override
    public void executeServer(@NotNull ServerPlayNetworking.Context context) {
        context.server().execute(() -> {
            ServerPlayer player = context.player();
            player.removeTag("about_to_be_chill_as_fuck");
            player.removeTag("cold_as_ice");
        });
    }
}
