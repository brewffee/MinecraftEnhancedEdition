package dev.tty7.mixintest.mixin;

import dev.tty7.mixintest.util.Util;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.WindCharge;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WindCharge.class)
public abstract class WindChargeMixin {
    @Inject(method = "explode", at = @At("HEAD"))
    private void mixintest$explode(@NotNull Vec3 position, CallbackInfo ci) {
        WindCharge windCharge = (WindCharge) (Object) this;
        Util.explode(windCharge.level(), position, 4f, false);
    }
}
