package dev.tty7.mixintest.mixin;

import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(ThrownEnderpearl.class)
public abstract class ThrownEnderpearlMixin {
    @ModifyConstant(method = "onHit", constant = @Constant(floatValue = 0.05F))
    private float rats(float constant) {
        return 1f;
    }
}
