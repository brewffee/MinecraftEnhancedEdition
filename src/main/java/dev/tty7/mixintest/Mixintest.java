package dev.tty7.mixintest;

import dev.tty7.mixintest.entity.FunnyGuy;
import dev.tty7.mixintest.entity.SpookyGuy;
import dev.tty7.mixintest.payload.ShitPayload;
import dev.tty7.mixintest.payload.TreasurePayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.level.gamerules.GameRules;

public class Mixintest implements ModInitializer {

    @Override
    public void onInitialize() {
        System.out.println("FUCL!");

        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            server.getGameRules().set(GameRules.IMMEDIATE_RESPAWN, true, server);
        });

        ServerEntityEvents.ENTITY_LOAD.register((entity, serverLevel) -> {
            // should be a spooky man
            if ((entity instanceof WitherSkeleton skeleton) && skeleton.entityTags().contains(SpookyGuy.ID)) SpookyGuy.makeSpooky(skeleton);

            // should be a funny man
            if ((entity instanceof Skeleton skeleton) && skeleton.entityTags().contains(FunnyGuy.ID)) FunnyGuy.makeFunny(skeleton);


        });

        ServerTickEvents.END_SERVER_TICK.register((server) -> {
           for (ServerPlayer player: server.getPlayerList().getPlayers()) {
               if (player.entityTags().contains("about_to_be_chill_as_fuck")) {
                   int frozenTicks = player.getTicksFrozen();

                   if (frozenTicks < 140) {
                       player.setTicksFrozen(frozenTicks + 4);
                   }

                   if (player.getTicksFrozen() >= 140) {
                       System.out.println("chill as fuck");
                       player.setDeltaMovement(0, 0, 0);
                       player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 3, 255));
                   }
               }
           }
        });

        PayloadTypeRegistry.serverboundPlay().register(
                TreasurePayload.TYPE,
                TreasurePayload.CODEC
        );

        PayloadTypeRegistry.serverboundPlay().register(
                ShitPayload.TYPE,
                ShitPayload.CODEC
        );

        ServerPlayNetworking.registerGlobalReceiver(
                TreasurePayload.TYPE,
                ((_, context) -> {
                    ServerPlayer player = context.player();
                    player.addTag("about_to_be_chill_as_fuck");
                    player.level().playSound(null, player.blockPosition(), SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.PLAYERS, 1, 1);
                })
        );

        ServerPlayNetworking.registerGlobalReceiver(
                ShitPayload.TYPE,
                ((_, context) -> {
                    ServerPlayer player = context.player();
                    player.removeTag("about_to_be_chill_as_fuck");
                    player.removeTag("cold_as_ice");
                })
        );
    }
}
