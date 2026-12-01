package dev.tty7.minecraftenhancededition.client.events;

import dev.tty7.minecraftenhancededition.payload.ShitPayload;
import dev.tty7.minecraftenhancededition.payload.TreasurePayload;
import dev.tty7.minecraftenhancededition.util.Util;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;

import static dev.tty7.minecraftenhancededition.MinecraftEnhancedEdition.LOGGER;

public class EndClientTick {
    private static boolean hadBooty = false;

    private static int missileId = -1;

    private static int missileTicks = 0;

    public static void trackMissile(int id) {
        missileId = id;
        missileTicks = 60;
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(EndClientTick::execute);
    }

    public static void execute(@NotNull Minecraft client) {
        if (client.player == null || client.level == null) {
            hadBooty = false;
            return;
        }

        missile(client);
        handleTheBooty(client);
    }

    private static void missile(@NotNull Minecraft client) {
        assert client.level != null;
        assert client.player != null;

        if (missileId != -1) {
            Entity entity = client.level.getEntity(missileId);

            if (entity instanceof AbstractArrow arrow && arrow.isAlive() && !Util.isAlmostZero(arrow.getDeltaMovement().lengthSqr()) && missileTicks > 0) {
                client.setCameraEntity(arrow);
                missileTicks--;
            } else {
                client.setCameraEntity(client.player);
                missileId = -1;
                missileTicks = 0;
            }
        }
    }

    private static void handleTheBooty(@NotNull Minecraft client) {
        assert client.level != null;
        assert client.player != null;

        boolean foundTheBooty = false;

        if (client.hitResult instanceof BlockHitResult hit) {
            BlockState state = client.level.getBlockState(hit.getBlockPos());
            foundTheBooty = state.is(Blocks.DIAMOND_ORE) || state.is(Blocks.DEEPSLATE_DIAMOND_ORE);
        }

        if (foundTheBooty && !hadBooty) {
            LOGGER.debug("holy fucking mackeroli");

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
