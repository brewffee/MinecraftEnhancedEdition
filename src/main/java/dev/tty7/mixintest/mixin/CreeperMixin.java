package dev.tty7.mixintest.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Creeper.class)
public abstract class CreeperMixin {
    @Unique
    private int hasFuckedYouUppppp = 0;

    @Invoker("explodeCreeper")
    protected abstract void doExplodeCreeper();

    @Inject(method = "setTarget", at = @At("TAIL"))
    private void enemySpotted(LivingEntity target, CallbackInfo ci) {
        Creeper creeper = (Creeper) (Object) this;

        if (target == null) hasFuckedYouUppppp = 0;

        if (!(target instanceof ServerPlayer) || creeper.level().isClientSide() || hasFuckedYouUppppp > 0) return;

        // surprise motherfucker
        creeper.level().playSound(
                null, creeper.blockPosition(), SoundEvents.EVOKER_PREPARE_WOLOLO, SoundSource.HOSTILE, 3.0f, 1.0f
        );

        Vec3 direction = target.position().subtract(creeper.position());
        double launchForce = Math.sqrt(direction.x * direction.x + direction.z * direction.z); // a guess

        if (launchForce > 0.0001) { // reasonable
            double speed = 2.4;
            double jump = 0.5;

            Vec3 newVelocity = new Vec3(
                    direction.x / launchForce * speed,
                    jump,
                    direction.z / launchForce * speed
            );

            hasFuckedYouUppppp = 40;
            creeper.setDeltaMovement(creeper.getDeltaMovement().add(newVelocity));
        }

        creeper.setSwellDir(1);
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void cooldownFoxyJumpscare(CallbackInfo ci) {
        if (hasFuckedYouUppppp > 0) hasFuckedYouUppppp--;
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void explodeAwesomely(CallbackInfo ci) {
        Creeper creeper = (Creeper) (Object) this;

        if (creeper.level().isClientSide() || !creeper.isAlive() || !(creeper.getTarget() instanceof ServerPlayer player)) {
            return;
        }

        if (creeper.distanceToSqr(player) <= 4.0) {
            doExplodeCreeper();
            Vec3 position = creeper.position();
            ServerLevel level = (ServerLevel) creeper.level();
            //ExperienceOrb.award(level, position, 1240);
        }
    }
}
