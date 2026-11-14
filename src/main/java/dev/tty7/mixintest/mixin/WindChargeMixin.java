package dev.tty7.mixintest.mixin;

import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.WindCharge;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WindCharge.class)
public abstract class WindChargeMixin {
    @Inject(method = "explode", at = @At("HEAD"))
    private void explode(@NotNull Vec3 position, CallbackInfo ci) {
        WindCharge windCharge = (WindCharge) (Object) this;

        windCharge.level().explode(
            windCharge,
            null,
            null,
            position.x(),
            position.y(),
            position.z(),
            4f,
            false,
            Level.ExplosionInteraction.TNT
        );
    }
}
