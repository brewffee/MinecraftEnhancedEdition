package dev.tty7.mixintest.payload;

import dev.tty7.mixintest.util.Util;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jetbrains.annotations.NotNull;

public record ShitPayload() implements CustomPacketPayload {
    public static final Type<@NotNull ShitPayload> TYPE = new Type<>(Util.id("shit"));

    public static final StreamCodec<@NotNull RegistryFriendlyByteBuf, @NotNull ShitPayload> CODEC = StreamCodec.unit(new ShitPayload());

    @Override
    public @NotNull Type<? extends @NotNull CustomPacketPayload> type() {
        return TYPE;
    }
}
