package dev.tty7.mixintest.entity;

import dev.tty7.mixintest.util.Util;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import org.jetbrains.annotations.NotNull;

public class FunnyGuy {
    public static final String ID = "mixintest:funny_guy";

    public static void makeFunny(@NotNull Skeleton skeleton) {
        if (skeleton.level().isClientSide()) return;

        System.out.println("what the fuck dude");
        AttributeInstance speed = skeleton.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            speed.addOrUpdateTransientModifier(
                    new AttributeModifier(Util.id("fast_as_fuck"), 0.4, AttributeModifier.Operation.ADD_MULTIPLIED_BASE)
            );
        }

        if (!skeleton.level().isClientSide()) {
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

            serverLevel.playSound(null, skeleton.blockPosition(), SoundEvents.ELDER_GUARDIAN_AMBIENT, SoundSource.HOSTILE, 1.2f, 1.0f);
        }
    }
}
