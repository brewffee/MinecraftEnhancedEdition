package dev.tty7.minecraftenhancededition.mixin;

import net.minecraft.world.entity.ai.control.BodyRotationControl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BodyRotationControl.class)
public abstract class BodyRotationControlMixin {
    @ModifyConstant(method = "clientTick", constant = @Constant(floatValue = 15.0F))
    private float mee$instantLookAngle(float constant) {
        return 0;
    }

    @ModifyConstant(method = "clientTick", constant = @Constant(intValue = 10))
    private int mee$instantDelay(int constant) {
        return 0;
    }

    @Redirect(method = "rotateBodyIfNecessary", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;rotateIfNecessary(FFF)F"))
    private float mee$rotateAsap(float baseAngle, float targetAngle, float maxAngleDiff) {
        return targetAngle;
    }

    @Redirect(method = "rotateHeadTowardsFront", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;rotateIfNecessary(FFF)F"))
    private float mee$rotateHeadAsap(float baseAngle, float targetAngle, float maxAngleDiff) {
        return targetAngle;
    }
}
