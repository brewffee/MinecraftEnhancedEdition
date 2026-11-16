package dev.tty7.mixintest.payload;

import dev.tty7.mixintest.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jetbrains.annotations.NotNull;

public record SmartPayload(BlockPos pos, boolean smart) implements CustomPacketPayload {
    public static final Type<@NotNull SmartPayload> TYPE = new Type<>(Util.id("smarts"));

    public static final StreamCodec<@NotNull RegistryFriendlyByteBuf, @NotNull SmartPayload> CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC,
                    SmartPayload::pos,
                    ByteBufCodecs.BOOL,
                    SmartPayload::smart,
                    SmartPayload::new
            );

    @Override
    public @NotNull Type<? extends @NotNull CustomPacketPayload> type() {
        return TYPE;
    }
}