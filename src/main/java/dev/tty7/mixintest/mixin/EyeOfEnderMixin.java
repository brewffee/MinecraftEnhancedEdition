package dev.tty7.mixintest.mixin;

import net.minecraft.world.entity.projectile.EyeOfEnder;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EyeOfEnder.class)
public abstract class EyeOfEnderMixin {
    @Shadow
    private int life;

    @ModifyConstant(method = "tick", constant = @Constant(doubleValue = 0.25))
    private double infinityMovemenrt(double constant) {
        return 0.01;
    }

    @ModifyConstant(method = "updateDeltaMovement", constant = @Constant(doubleValue = 1.0, ordinal = 0))
    private static double upd(double constant) {
        return 23;
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void boomBoomBoom(CallbackInfo ci) {
        EyeOfEnder eye = (EyeOfEnder) (Object) this;

        Vec3 movement = eye.getDeltaMovement();
        eye.setDeltaMovement(
                movement.x + (movement.x/3),
                movement.y,
                movement.z + (movement.z/3)
        );

        if (eye.level().isClientSide()) return;
        HitResult hit = eye.pick(4, 0, true);

        if (hit.getType() == HitResult.Type.BLOCK) {
            BlockHitResult blockHit = (BlockHitResult) hit;

            eye.level().explode(
                    eye,
                    blockHit.getLocation().x,
                    blockHit.getLocation().y,
                    blockHit.getLocation().z,
                    2f,
                    Level.ExplosionInteraction.TNT
            );
        }

        if (this.life >= 80) {
            eye.level().explode(
                    eye,
                    eye.getX(), eye.getY(),eye.getZ(),
                    3f,
                    Level.ExplosionInteraction.TNT
            );
        }
    }
}
