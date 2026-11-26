package dev.tty7.mixintest.entity;

import dev.tty7.mixintest.util.Util;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public class Skeletons {
    public static final String FUNNY_GUY = Util.id("funny_guy").toString();
    public static final String SPOOKY_GUY= Util.id("spooky_guy").toString();

    public static final Set<String> TYPES = Set.of(FUNNY_GUY, SPOOKY_GUY);
    public static final Set<String> MARKS = Set.of("marked_for_death", "marked_for_life");

    public static void transform(@NotNull AbstractSkeleton skeleton) {
        if (skeleton.level().isClientSide()) return;

        System.out.println("what the fuck dude");
        AttributeInstance speed = skeleton.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            speed.addOrUpdateTransientModifier(
                new AttributeModifier(Util.id("fast_as_fuck"), 0.4, AttributeModifier.Operation.ADD_MULTIPLIED_BASE)
            );
        }

        ServerLevel serverLevel = (ServerLevel) skeleton.level();
        serverLevel.sendParticles(
            ParticleTypes.SOUL,
            skeleton.getX(),
            skeleton.getY() + 1,
            skeleton.getZ(),
            100,
            0.5, 0.8, 0.5,
            0.02
        );

        skeleton.playSound(SoundEvents.ELDER_GUARDIAN_AMBIENT);
    }

    public static boolean createSkeleton(@NotNull AbstractSkeleton skeleton, @NotNull Set<String> entityTags) {
        AbstractSkeleton newGuy = null;

        if (entityTags.contains("marked_for_death")) {
            newGuy = EntityType.WITHER_SKELETON.create(skeleton.level(), EntitySpawnReason.BUCKET);

            if (newGuy == null) return false;

            newGuy.addTag(Skeletons.SPOOKY_GUY);

        } else if (entityTags.contains("marked_for_life")) {
            newGuy = EntityType.SKELETON.create(skeleton.level(), EntitySpawnReason.BUCKET);

            if (newGuy == null) return false;

            newGuy.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BOW));
            newGuy.setArrowCount(25565);
            newGuy.addTag(Skeletons.FUNNY_GUY);
        }

        if (newGuy == null) return false;

        newGuy.setPos(skeleton.position());
        newGuy.setXRot(skeleton.getXRot());
        newGuy.setYRot(skeleton.getYRot());
        newGuy.setYBodyRot(skeleton.yBodyRot);
        newGuy.setDeltaMovement(skeleton.getDeltaMovement());

        if (!skeleton.level().addFreshEntity(newGuy)) {
            return false;
        }

        Skeletons.transform(newGuy);

        skeleton.discard();
        return true;
    }
}
