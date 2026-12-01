package dev.tty7.minecraftenhancededition.payload;

import dev.tty7.minecraftenhancededition.util.Util;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import org.jetbrains.annotations.NotNull;

public record TreasurePayload() implements Payload {
    public static final Type<@NotNull TreasurePayload> TYPE = new Type<>(Util.id("treasure"));

    public static final StreamCodec<@NotNull RegistryFriendlyByteBuf, @NotNull TreasurePayload> CODEC = StreamCodec.unit(new TreasurePayload());

    @Override
    public @NotNull Type<? extends @NotNull CustomPacketPayload> type() {
        return TYPE;
    }

    public static void register(@NotNull Payload.Direction dir) {
        if (dir.has(Payload.Direction.SERVER)) PayloadTypeRegistry.serverboundPlay().register(TYPE, CODEC);
        if (dir.has(Payload.Direction.CLIENT)) PayloadTypeRegistry.clientboundPlay().register(TYPE, CODEC);

        ServerPlayNetworking.registerGlobalReceiver(TreasurePayload.TYPE, TreasurePayload::executeServer);
    }

    @Override
    public void executeServer(ServerPlayNetworking.@NotNull Context context) {
        context.server().execute(() -> {
            ServerPlayer player = context.player();

            player.addTag("about_to_be_chill_as_fuck");
            player.level().playSound(null, player.blockPosition(), SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.PLAYERS, 1, 1);
        });
    }
}
