package dev.tty7.mixintest.client;

import dev.tty7.mixintest.payload.ShitPayload;
import dev.tty7.mixintest.payload.TreasurePayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class MixintestClient implements ClientModInitializer {
    boolean hadBooty = false;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register((client) -> {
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
                System.out.println("holy fucking mackeroli ");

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
        });
    }
}
