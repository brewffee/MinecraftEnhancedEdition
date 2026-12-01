package dev.tty7.minecraftenhancededition.client.mixin;

import dev.tty7.minecraftenhancededition.util.Util;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow
    private Vec3 position;

    @Unique
    private Vec3 mee$prevVelocity = Vec3.ZERO;

    @Unique
    private int mee$prevArrow = -1;

    @Shadow
    protected abstract void setPosition(Vec3 position);

    @Shadow
    protected abstract void setRotation(float yRot, float xRot);

    @Inject(method = "alignWithEntity", at = @At("TAIL"))
    private void mee$thanksObama(float partialTicks, CallbackInfo ci) {
        Camera camera = (Camera) (Object) this;
        if (!(camera.entity() instanceof AbstractArrow arrow)) {
            mee$prevArrow = -1;
            return;
        }

        Vec3 realVelocity = arrow.getDeltaMovement();

        if (mee$prevArrow != arrow.getId()) {
            mee$prevVelocity = realVelocity;
            mee$prevArrow = arrow.getId();
        }

        // juuust like those 60fps anime edits
        Vec3 velocity = mee$prevVelocity.lerp(realVelocity, partialTicks);

        if (Util.isAlmostZero(velocity.lengthSqr())) return;

        Vec2 rotation = velocity.rotation();

        Vec3 forward = Vec3.directionFromRotation(rotation.x, rotation.y);
        Vec3 offset = forward.scale(-4).add(0, 1.2, 0);

        setPosition(position.add(offset));
        setRotation(rotation.y, rotation.x + 4);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void mee$saveArrowVelocity(CallbackInfo ci) {
        Camera camera = (Camera) (Object) this;

        if (camera.entity() instanceof AbstractArrow arrow) {
            mee$prevVelocity = arrow.getDeltaMovement();
            mee$prevArrow = arrow.getId();
        }
    }
}