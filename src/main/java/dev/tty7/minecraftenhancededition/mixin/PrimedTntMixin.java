package dev.tty7.minecraftenhancededition.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.PrimedTnt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PrimedTnt.class)
public abstract class PrimedTntMixin {
    @Inject(method = "explode", at = @At("HEAD"), cancellable = true)
    private void mee$moreEfficientBombs(CallbackInfo ci) {
        PrimedTnt tnt = (PrimedTnt) (Object) this;
        if (tnt.level().isClientSide()) return;

        EntityType.CREEPER.spawn((ServerLevel) tnt.level(), tnt.blockPosition(), EntitySpawnReason.BUCKET);

        tnt.discard();
        ci.cancel();
    }
}
