package dev.tty7.mixintest;

import dev.tty7.mixintest.entity.FunnyGuy;
import dev.tty7.mixintest.entity.SpookyGuy;
import dev.tty7.mixintest.payload.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gamerules.GameRules;

import java.util.List;

public class Mixintest implements ModInitializer {
    private static final List<Item> ITEMS = BuiltInRegistries.ITEM.stream().toList();

    @Override
    public void onInitialize() {
        System.out.println("FUCL!");

        ServerLifecycleEvents.SERVER_STARTED.register(server -> server.getGameRules().set(GameRules.IMMEDIATE_RESPAWN, true, server));

        ServerEntityEvents.ENTITY_LOAD.register((entity, _) -> {
            // should be a spooky man
            if ((entity instanceof WitherSkeleton skeleton) && skeleton.entityTags().contains(SpookyGuy.ID)) SpookyGuy.makeSpooky(skeleton);

            // should be a funny man
            if ((entity instanceof Skeleton skeleton) && skeleton.entityTags().contains(FunnyGuy.ID)) FunnyGuy.makeFunny(skeleton);

            if (entity instanceof Zombie zobie) {
                for (InteractionHand hand: InteractionHand.values()) {
                    if (!zobie.getItemInHand(hand).isEmpty()) continue;
                    Item item = ITEMS.get(zobie.getRandom().nextInt(ITEMS.size()));
                    zobie.setItemInHand(hand, new ItemStack(item));
                }
            }
        });

        ServerTickEvents.END_SERVER_TICK.register((server) -> {
           for (ServerPlayer player: server.getPlayerList().getPlayers()) {
               if (player.entityTags().contains("about_to_be_chill_as_fuck")) {
                   int frozenTicks = player.getTicksFrozen();

                   if (frozenTicks < 140) {
                       player.setTicksFrozen(frozenTicks + 12);
                   }

                   if (player.getTicksFrozen() >= 140) {
                       System.out.println("chill as fuck");
                       player.setDeltaMovement(0, 0, 0);
                       player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 3, 255));
                   }
               }
           }
        });

        InventoryPayload.register(PayloadDirection.SERVER);
        InventoryPayload.initialize();

        TreasurePayload.register(PayloadDirection.SERVER);
        TreasurePayload.initialize();

        ShitPayload.register(PayloadDirection.SERVER);
        ShitPayload.initialize();

        SmartPayload.register(PayloadDirection.SERVER);

        SmartPayload.initialize();

        JBLPayload.register(PayloadDirection.BOTH);
        JBLPayload.initialize();
    }
}
