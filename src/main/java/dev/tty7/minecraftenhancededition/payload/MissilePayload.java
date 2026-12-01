package dev.tty7.minecraftenhancededition.payload;

import dev.tty7.minecraftenhancededition.util.Util;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jetbrains.annotations.NotNull;

public record MissilePayload(int arrow) implements CustomPacketPayload {
    public static final Type<@NotNull MissilePayload> TYPE = new Type<>(Util.id("missile"));

    public static final StreamCodec<@NotNull RegistryFriendlyByteBuf, @NotNull MissilePayload> CODEC =
            StreamCodec.composite(
                ByteBufCodecs.INT, MissilePayload::arrow,
                MissilePayload::new
            );

    @Override
    public @NotNull Type<? extends @NotNull CustomPacketPayload> type() {
        return TYPE;
    }

    public static void register() {
        PayloadTypeRegistry.clientboundPlay().register(TYPE, CODEC);
    }
}