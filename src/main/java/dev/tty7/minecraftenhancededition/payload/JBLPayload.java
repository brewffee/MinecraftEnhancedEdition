package dev.tty7.minecraftenhancededition.payload;

import dev.tty7.minecraftenhancededition.util.Util;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public record JBLPayload(String message, boolean interrupt, UUID speaker) implements Payload {
    public static final Type<@NotNull JBLPayload> TYPE = new Type<>(Util.id("jbl"));

    public static final StreamCodec<@NotNull RegistryFriendlyByteBuf, @NotNull JBLPayload> CODEC =
            StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, JBLPayload::message,
                ByteBufCodecs.BOOL, JBLPayload::interrupt,
                UUIDUtil.STREAM_CODEC, JBLPayload::speaker,
                JBLPayload::new
            );

    @Override
    public @NotNull Type<? extends @NotNull CustomPacketPayload> type() {
        return TYPE;
    }

    public static void register(@NotNull Payload.Direction dir) {
        if (dir.has(Payload.Direction.SERVER)) PayloadTypeRegistry.serverboundPlay().register(TYPE, CODEC);
        if (dir.has(Payload.Direction.CLIENT)) PayloadTypeRegistry.clientboundPlay().register(TYPE, CODEC);
        
        ServerPlayNetworking.registerGlobalReceiver(JBLPayload.TYPE, JBLPayload::executeServer);
    }

    @Override
    public void executeServer(ServerPlayNetworking.@NotNull Context context) {
        context.server().execute(() -> {
            ServerPlayer player = context.player();

            for (ServerPlayer other: player.level().players()) {
                if (other != player) {
                    ServerPlayNetworking.send(other, new JBLPayload(this.message(), this.interrupt(), player.getUUID()));
                }
            }
        });
    }
}
