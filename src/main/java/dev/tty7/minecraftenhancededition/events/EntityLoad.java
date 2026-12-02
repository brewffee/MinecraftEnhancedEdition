package dev.tty7.minecraftenhancededition.events;

import dev.tty7.minecraftenhancededition.entity.Skeletons;
import dev.tty7.minecraftenhancededition.util.Groups;
import dev.tty7.minecraftenhancededition.util.Util;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Collections;

public class EntityLoad {
    public static void register() {
        ServerEntityEvents.ENTITY_LOAD.register(EntityLoad::execute);
    }

    public static void execute(Entity entity, ServerLevel level) {
        if ((entity instanceof AbstractSkeleton skele)) {
            if (!Collections.disjoint(skele.entityTags(), Skeletons.TYPES)) return;
            if (Collections.disjoint(skele.entityTags(), Skeletons.MARKS)) return;

            Skeletons.createSkeleton(skele, skele.entityTags());
        }

        if (entity instanceof Zombie zobie) {
            for (InteractionHand hand: InteractionHand.values()) {
                if (!zobie.getItemInHand(hand).isEmpty()) continue;
                Item item = Util.randomEntry(Groups.ALL_ITEMS, zobie);
                zobie.setItemInHand(hand, new ItemStack(item));
            }
        }
    }
}
