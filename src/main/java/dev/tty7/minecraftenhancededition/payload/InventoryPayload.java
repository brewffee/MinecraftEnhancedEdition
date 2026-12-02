package dev.tty7.minecraftenhancededition.payload;

import dev.tty7.minecraftenhancededition.util.Util;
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

public record InventoryPayload() implements CustomPacketPayload {
    public static final Type<@NotNull InventoryPayload> TYPE = new Type<>(Util.id("inventory"));

    public static final StreamCodec<@NotNull RegistryFriendlyByteBuf, @NotNull InventoryPayload> CODEC = StreamCodec.unit(new InventoryPayload());

    @Override
    public @NotNull Type<? extends @NotNull CustomPacketPayload> type() {
        return TYPE;
    }

    public static void register() {
        PayloadTypeRegistry.serverboundPlay().register(TYPE, CODEC);
        ServerPlayNetworking.registerGlobalReceiver(InventoryPayload.TYPE, InventoryPayload::executeServer);
    }

    private void executeServer(ServerPlayNetworking.@NotNull Context context) {
        context.server().execute(() -> {
            ServerPlayer player = context.player();

            List<Integer> occupied = new ArrayList<>(), empty = new ArrayList<>();

            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                if (player.getInventory().getItem(i).isEmpty()) {
                    empty.add(i);
                } else {
                    occupied.add(i);
                }
            }

            if (occupied.size() <= 10 || empty.isEmpty()) return;
            if (occupied.size() <= 20 && !Util.randomChance(player, 12)) return;

            int victim = Util.randomEntry(occupied, player.getRandom());
            int dest = Util.randomEntry(empty, player.getRandom());

            ItemStack stack = player.getInventory().getItem(victim);

            player.getInventory().setItem(dest, stack);
            player.getInventory().setItem(victim, ItemStack.EMPTY);

            player.containerMenu.broadcastChanges();
        });
    }
}
