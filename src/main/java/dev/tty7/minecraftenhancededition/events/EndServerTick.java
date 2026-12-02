package dev.tty7.minecraftenhancededition.events;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import static dev.tty7.minecraftenhancededition.MinecraftEnhancedEdition.LOGGER;

public class EndServerTick {
    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(EndServerTick::execute);
    }

    public static void execute(@NotNull MinecraftServer server) {
        for (ServerPlayer player: server.getPlayerList().getPlayers()) {
            if (player.entityTags().contains("about_to_be_chill_as_fuck")) {
                int frozenTicks = player.getTicksFrozen();

                if (frozenTicks < 140) {
                    player.setTicksFrozen(frozenTicks + 12);
                }

                if (player.getTicksFrozen() >= 140) {
                    LOGGER.debug("chill as fuck");
                    player.setDeltaMovement(Vec3.ZERO);
                    player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 3, 255));
                }
            }
        }
    }
}
