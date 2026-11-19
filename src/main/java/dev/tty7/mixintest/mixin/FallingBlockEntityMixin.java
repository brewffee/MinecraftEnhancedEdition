package dev.tty7.mixintest.mixin;

import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FallingBlockEntity.class)
public abstract class FallingBlockEntityMixin {
    @Inject(method = "tick", at = @At("TAIL"), cancellable = true)
    private void mixintest$toTheSkies(@NotNull CallbackInfo ci) {
        FallingBlockEntity fbe = (FallingBlockEntity) (Object) this;

        Vec3 deltaMovement = fbe.getDeltaMovement();
        fbe.setDeltaMovement(
            deltaMovement.x,
            -deltaMovement.y * 2,
            deltaMovement.z
        );

        ci.cancel();
    }
}
