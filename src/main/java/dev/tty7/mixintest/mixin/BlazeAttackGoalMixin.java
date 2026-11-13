package dev.tty7.mixintest.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.WindCharge;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.world.entity.monster.Blaze$BlazeAttackGoal")
public abstract class BlazeAttackGoalMixin {
    @Shadow
    private int attackTime;

    @Shadow
    private int attackStep;

    @Inject(method = "tick", at = @At("HEAD"))
    private void infiniteRounds(CallbackInfo ci) {
        attackStep = 1;

        if (attackTime > 12) attackTime = 12;
    }

    @ModifyArg(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;triangle(DD)D"), index = 1)
    private double wideSpread(double deviation) {
        return deviation * 2.2;
    }

    @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean checkOutMyBalls(Level level, Entity entity) {
        if (!(entity instanceof SmallFireball fireball)) {
            return level.addFreshEntity(entity);
        }

        Blaze blaze = (Blaze) fireball.getOwner();
        if (blaze == null) return level.addFreshEntity(fireball);

        int type = blaze.getRandom().nextInt(3);

        if (type == 0) {
            WindCharge windCharge = new WindCharge(
                    level,
                    fireball.getX(),
                    fireball.getY(),
                    fireball.getZ(),
                    fireball.getDeltaMovement().scale(16.0)
            );

            windCharge.setOwner(blaze);
            windCharge.setDeltaMovement(
                    fireball.getDeltaMovement().scale(16.0)
            );
            return level.addFreshEntity(windCharge);
        }

        if (type == 1) {
            LargeFireball largeFireball = new LargeFireball(level, blaze, fireball.getDeltaMovement(), 1);
            largeFireball.setPos(
                    fireball.getX(),
                    fireball.getY(),
                    fireball.getZ()
            );
            largeFireball.setOwner(blaze);
            return level.addFreshEntity(largeFireball);

        }

        return level.addFreshEntity(fireball);
    }
}
