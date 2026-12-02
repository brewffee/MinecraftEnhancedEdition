package dev.tty7.minecraftenhancededition.mixin;

import dev.tty7.minecraftenhancededition.util.Util;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(ThrowableProjectile.class)
public abstract class ThrownProjectileMixin {
    @ModifyConstant(method = "getDefaultGravity", constant = @Constant(doubleValue = 0.03))
    private double mee$nograv(double constant) {
        ThrowableProjectile proj = (ThrowableProjectile) (Object) this;
        if (proj instanceof ThrownEnderpearl && proj.spawnReason() != EntitySpawnReason.BUCKET) return 0;
        else return Util.randomDouble(proj) * 0.1;
    }
}