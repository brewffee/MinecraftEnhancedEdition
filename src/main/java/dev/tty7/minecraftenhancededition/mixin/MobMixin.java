package dev.tty7.minecraftenhancededition.mixin;

import dev.tty7.minecraftenhancededition.util.Util;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.cow.Cow;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mob.class)
public abstract class MobMixin {
    @Unique
    private int mee$flameTimer = 0;

    @Unique
    private int mee$GrrrTimer = 0;

    @Unique
    private int mee$timeToChill = (20 * 60) * 2;

    @Inject(method = "isSaddled", at = @At("HEAD"), cancellable = true)
    private void mee$cantMan(@NotNull CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void mee$cowsCanFly(CallbackInfo ci) {
        Mob mob = (Mob) (Object) this;
        if (mob.level().isClientSide()) return;

        if (mob instanceof Cow) {
            if (!mob.entityTags().contains("sheared") && mob.onGround() && Util.randomChance(mob, 20)) {
                mob.jumpFromGround();
            } else if (mob.entityTags().contains("sheared") && mob.level() instanceof ServerLevel level) {
                if (mee$GrrrTimer <= 0) {
                    // particle
                    level.sendParticles(
                        ParticleTypes.RAID_OMEN,
                        mob.getX(), mob.getY() + 0.6, mob.getZ(),
                        3,
                        0.5, 1, 0.5,
                        0.2
                    );

                    mee$GrrrTimer = 6 + Util.randomInt(mob, 12);
                }

                if (mee$flameTimer <= 0) {
                    level.sendParticles(
                        ParticleTypes.FLAME,
                        mob.getX(), mob.getY() + 0.6, mob.getZ(),
                        8,
                        0.5, 0.5, 0.5,
                        0.05
                    );

                    mee$flameTimer = 2 + Util.randomInt(mob, 10);
                }


                if (mee$timeToChill <= 0) {
                    mee$timeToChill = (20 * 60) * 2;
                    mob.entityTags().remove("sheared");
                }

                mee$GrrrTimer--;
                mee$flameTimer--;
                mee$timeToChill--;
            }
        }
    }

    @ModifyConstant(method = "getHeadRotSpeed", constant = @Constant(intValue = 10))
    private int mee$owl(int constant) {
        return 256;
    }

    @ModifyConstant(method = "getMaxHeadXRot", constant = @Constant(intValue = 40))
    private int mee$owl2(int constant) {
        return 360;
    }

    @ModifyConstant(method = "getMaxHeadYRot", constant = @Constant(intValue = 75))
    private int mee$owl3(int constant) {
        return 90;
    }
}
