package dev.tty7.mixintest.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ThrownEnderpearl.class)
public abstract class ThrownEnderpearlMixin {
    @Shadow
    protected abstract void onHit(HitResult hitResult);

    @Unique
    private int life;
    
    @ModifyConstant(method = "onHit", constant = @Constant(floatValue = 0.05F))
    private float rats(float constant) {
        return 1f;
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void boomBoomBoomLater(CallbackInfo ci) {
        ThrownEnderpearl pearl = (ThrownEnderpearl) (Object) this;
        if (pearl.level().isClientSide()) return;

        this.life++;
        if (this.life >= 40) {
            Vec3 location = new Vec3(pearl.getX(), pearl.getY(),pearl.getZ());

            pearl.level().explode(
                    pearl,
                    location.x, location.y, location.z,
                    2.5f,
                    Level.ExplosionInteraction.TNT
            );

            this.onHit(new BlockHitResult(location, Direction.NORTH, BlockPos.containing(location), false));
        }
    }
}
