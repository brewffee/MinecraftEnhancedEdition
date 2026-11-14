package dev.tty7.mixintest.mixin;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge.EXPLOSION_DAMAGE_CALCULATOR;

@Mixin(Projectile.class)
public abstract class ProjectileMixin {
    @Unique
    private void awesomeExplode(@NotNull Vec3 pos) {
        Projectile proj = (Projectile) (Object) this;

        proj.level().explode(
                proj,
                null,
                EXPLOSION_DAMAGE_CALCULATOR,
                pos.x(), pos.y(), pos.z(),
                1.2F,
                false,
                Level.ExplosionInteraction.TRIGGER,
                ParticleTypes.GUST_EMITTER_SMALL,
                ParticleTypes.GUST_EMITTER_LARGE,
                WeightedList.of(),
                SoundEvents.WIND_CHARGE_BURST
        );
    }

    @Inject(method = "onHitEntity", at = @At("HEAD"))
    private void windCharge(EntityHitResult hitResult, CallbackInfo ci) {
        Projectile proj = (Projectile) (Object) this;
        if (!(proj instanceof ThrowableItemProjectile)) return;

        this.awesomeExplode(hitResult.getLocation());
    }
}
