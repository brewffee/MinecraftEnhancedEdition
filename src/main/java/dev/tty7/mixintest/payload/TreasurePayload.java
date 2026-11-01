package dev.tty7.mixintest.payload;

import dev.tty7.mixintest.util.Util;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jetbrains.annotations.NotNull;

public record TreasurePayload() implements CustomPacketPayload {
    public static final Type<@NotNull TreasurePayload> TYPE = new Type<>(Util.id("treasure"));

    public static final StreamCodec<@NotNull RegistryFriendlyByteBuf, @NotNull TreasurePayload> CODEC = StreamCodec.unit(new TreasurePayload());

    @Override
    public @NotNull Type<? extends @NotNull CustomPacketPayload> type() {
        return TYPE;
    }
}
