package dev.tty7.minecraftenhancededition.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.SlimeBlock;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SlimeBlock.class)
public abstract class SlimeBlockMixin {
    @Inject(method = "bounceUp", at = @At("HEAD"), cancellable = true)
    private void mee$bounceUp(@NotNull Entity entity, CallbackInfo ci) {
        Vec3 movement = entity.getDeltaMovement();
        if (movement.y < 0) entity.setDeltaMovement(movement.x, -movement.y * 3, movement.z);
        ci.cancel();
    }
}
