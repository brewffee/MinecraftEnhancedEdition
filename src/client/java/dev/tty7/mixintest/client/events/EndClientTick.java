package dev.tty7.mixintest.client.events;

import dev.tty7.mixintest.payload.ShitPayload;
import dev.tty7.mixintest.payload.TreasurePayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;

public class EndClientTick {
    private static boolean hadBooty = false;

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(EndClientTick::execute);
    }

    public static void execute(@NotNull Minecraft client) {
        if (client.player == null || client.level == null) {
            hadBooty = false;
            return;
        }

        boolean foundTheBooty = false;

        if (client.hitResult instanceof BlockHitResult hit) {
            BlockState state = client.level.getBlockState(hit.getBlockPos());
            foundTheBooty = state.is(Blocks.DIAMOND_ORE) || state.is(Blocks.DEEPSLATE_DIAMOND_ORE);
        }

        if (foundTheBooty && !hadBooty) {
            System.out.println("holy fucking mackeroli");

            client.level.addParticle(
                    ParticleTypes.ELDER_GUARDIAN,
                    client.player.getX(),
                    client.player.getY(),
                    client.player.getZ(),
                    0, 0, 0
            );

            ClientPlayNetworking.send(new TreasurePayload());
        }

        if (!foundTheBooty && hadBooty) {
            ClientPlayNetworking.send(new ShitPayload());
        }

        hadBooty = foundTheBooty;
    }
}
