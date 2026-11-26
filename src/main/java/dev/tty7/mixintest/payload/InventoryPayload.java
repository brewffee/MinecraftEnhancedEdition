package dev.tty7.mixintest.payload;

import dev.tty7.mixintest.util.Util;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public record InventoryPayload() implements Payload {
    public static final Type<@NotNull InventoryPayload> TYPE = new Type<>(Util.id("inventory"));

    public static final StreamCodec<@NotNull RegistryFriendlyByteBuf, @NotNull InventoryPayload> CODEC = StreamCodec.unit(new InventoryPayload());

    @Override
    public @NotNull Type<? extends @NotNull CustomPacketPayload> type() {
        return TYPE;
    }

    public static void register(@NotNull PayloadDirection dir) {
        if (dir.has(PayloadDirection.SERVER)) PayloadTypeRegistry.serverboundPlay().register(TYPE, CODEC);
        if (dir.has(PayloadDirection.CLIENT)) PayloadTypeRegistry.clientboundPlay().register(TYPE, CODEC);
    }

    public static void initialize() {
        ServerPlayNetworking.registerGlobalReceiver(InventoryPayload.TYPE, InventoryPayload::executeServer);
    }

    @Override
    public void executeServer(ServerPlayNetworking.@NotNull Context context) {
        context.server().execute(() -> {
            ServerPlayer player = context.player();

            List<Integer> occupied = new ArrayList<>();
            List<Integer> empty = new ArrayList<>();

            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                if (player.getInventory().getItem(i).isEmpty()) {
                    empty.add(i);
                } else {
                    occupied.add(i);
                }
            }

            if (occupied.size() <= 10 || empty.isEmpty()) return;
            if (occupied.size() <= 20 && player.getRandom().nextInt(12) != 0) return;

            int victim = occupied.get(player.getRandom().nextInt(occupied.size()));
            int dest = empty.get(player.getRandom().nextInt(empty.size()));

            ItemStack stack = player.getInventory().getItem(victim);

            player.getInventory().setItem(dest, stack);
            player.getInventory().setItem(victim, ItemStack.EMPTY);

            player.containerMenu.broadcastChanges();
        });
    }
}
