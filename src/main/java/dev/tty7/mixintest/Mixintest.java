package dev.tty7.mixintest;

import dev.tty7.mixintest.entity.FunnyGuy;
import dev.tty7.mixintest.entity.SpookyGuy;
import dev.tty7.mixintest.payload.JBLPayload;
import dev.tty7.mixintest.payload.ShitPayload;
import dev.tty7.mixintest.payload.SmartPayload;
import dev.tty7.mixintest.payload.TreasurePayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EndPortalFrameBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.minecraft.world.level.gamerules.GameRules;

import java.util.List;

public class Mixintest implements ModInitializer {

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
                List<Item> items = BuiltInRegistries.ITEM.stream().toList();

                ItemStack mainItem = zobie.getItemInHand(InteractionHand.MAIN_HAND);
                if (mainItem == ItemStack.EMPTY) {
                    Item item = items.get(zobie.getRandom().nextInt(items.size()));
                    zobie.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
                }

                ItemStack offItem = zobie.getItemInHand(InteractionHand.OFF_HAND);
                if (offItem == ItemStack.EMPTY) {
                    Item item = items.get(zobie.getRandom().nextInt(items.size()));
                    zobie.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(item));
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

        PayloadTypeRegistry.serverboundPlay().register(
                TreasurePayload.TYPE,
                TreasurePayload.CODEC
        );

        PayloadTypeRegistry.serverboundPlay().register(
                ShitPayload.TYPE,
                ShitPayload.CODEC
        );

        PayloadTypeRegistry.serverboundPlay().register(
                SmartPayload.TYPE,
                SmartPayload.CODEC
        );

        PayloadTypeRegistry.serverboundPlay().register(
                JBLPayload.TYPE,
                JBLPayload.CODEC
        );

        PayloadTypeRegistry.clientboundPlay().register(
                JBLPayload.TYPE,
                JBLPayload.CODEC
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

        ServerPlayNetworking.registerGlobalReceiver(
                SmartPayload.TYPE,
                ((payload, context) -> {
                    System.out.println("smarts");

                    BlockPos pos = payload.pos();
                    ServerPlayer player = context.player();
                    ServerLevel level = context.player().level();

                    BlockState state = level.getBlockState(pos);
                    if (!state.is(Blocks.END_PORTAL_FRAME)) return;

                    //EnderEyeItem.useOn
                    if (payload.smart()) {
                        BlockState newState = state.setValue(EndPortalFrameBlock.HAS_EYE, true);
                        Block.pushEntitiesUp(state, newState, level, pos);
                        level.setBlock(pos, newState, 2);
                        level.updateNeighbourForOutputSignal(pos, Blocks.END_PORTAL_FRAME);

                        level.levelEvent(1503, pos, 0);

                        BlockPattern.BlockPatternMatch match = EndPortalFrameBlock.getOrCreatePortalShape().find(level, pos);
                        if (match != null) {
                            BlockPos blockPos = match.getFrontTopLeft().offset(-3, 0, -3);

                            for (int x = 0; x < 3; x++) {
                                for (int z = 0; z < 3; z++) {
                                    BlockPos portalBlockPos = blockPos.offset(x, 0, z);
                                    level.destroyBlock(portalBlockPos, true, null);
                                    level.setBlock(portalBlockPos, Blocks.END_PORTAL.defaultBlockState(), 2);
                                }
                            }

                            level.globalLevelEvent(1038, blockPos.offset(1, 0, 1), 0);
                        }
                    } else {
                        level.playSound(
                                null,
                                pos,
                                SoundEvents.ENDER_EYE_DEATH,
                                SoundSource.BLOCKS
                        );
                    }

                    ItemStack useHand = player.getMainHandItem();
                    if (!useHand.is(Items.ENDER_EYE)) useHand = player.getOffhandItem();
                    if (!useHand.is(Items.ENDER_EYE)) return; //what?? are you stupid?

                    useHand.shrink(1);

                })
        );

        ServerPlayNetworking.registerGlobalReceiver(
                JBLPayload.TYPE,
                ((payload, context) -> {
                    ServerPlayer player = context.player();

                    for (ServerPlayer other: player.level().players()) {
                        if (other != player) {
                            ServerPlayNetworking.send(other, new JBLPayload(payload.message(), payload.interrupt(), player.getUUID()));
                        }
                    }
                })
        );
    }
}
