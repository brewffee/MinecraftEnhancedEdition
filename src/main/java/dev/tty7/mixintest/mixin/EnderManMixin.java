package dev.tty7.mixintest.mixin;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.EnderMan;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnderMan.class)
public abstract class EnderManMixin {
    @Inject(method = "teleport(DDD)Z", at = @At("HEAD"))
    private void mixintest$swapping(@NotNull CallbackInfoReturnable<Boolean> cir) {
        EnderMan man = (EnderMan) (Object) this;

        LivingEntity target = man.getTarget();
        if (target == null) return;

        target.teleportTo(man.getX(), man.getY(), man.getZ());
        man.level().playSound(
            null,
            man.getX(), man.getY(), man.getZ(),
            SoundEvents.ENDERMAN_TELEPORT,
            man.getSoundSource(),
            1f, 1f
        );
    }

    @Mixin(targets = "net.minecraft.world.entity.monster.EnderMan$EndermanTakeBlockGoal")
    public abstract static class EndermanTakeBlockGoalMixin {
        @ModifyConstant(method = "canUse", constant = @Constant(intValue = 20))
        private int mixintest$alwaysTaking(int constant) {
            return 1;
        }
    }

    @Mixin(targets = "net.minecraft.world.entity.monster.EnderMan$EndermanLeaveBlockGoal")
    public abstract static class EndermanLeaveBlockGoalMixin {
        @ModifyConstant(method = "canUse", constant = @Constant(intValue = 2000))
        private int mixintest$alwaysTaking(int constant) {
            return 20;
        }
    }
}
