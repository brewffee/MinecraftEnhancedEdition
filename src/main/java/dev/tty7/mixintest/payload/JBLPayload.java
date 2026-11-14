package dev.tty7.mixintest.payload;

import dev.tty7.mixintest.util.Util;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public record JBLPayload(String message, boolean interrupt, UUID speaker) implements CustomPacketPayload {
    public static final Type<@NotNull JBLPayload> TYPE = new Type<>(Util.id("jbl"));

    public static final StreamCodec<@NotNull RegistryFriendlyByteBuf, @NotNull JBLPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8,
                    JBLPayload::message,
                    ByteBufCodecs.BOOL,
                    JBLPayload::interrupt,
                    UUIDUtil.STREAM_CODEC,
                    JBLPayload::speaker,
                    JBLPayload::new
            );

    @Override
    public @NotNull Type<? extends @NotNull CustomPacketPayload> type() {
        return TYPE;
    }
}