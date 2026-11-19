package dev.tty7.mixintest.mixin;

import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.Creeper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PrimedTnt.class)
public abstract class PrimedTntMixin {
    @Inject(method = "explode", at = @At("HEAD"), cancellable = true)
    private void mixintest$moreEfficientBombs(CallbackInfo ci) {
        PrimedTnt tnt = (PrimedTnt) (Object) this;
        if (tnt.level().isClientSide()) return;

        Creeper oppenheimer = EntityType.CREEPER.create(tnt.level(), EntitySpawnReason.BUCKET);
        if (oppenheimer == null) return;

        oppenheimer.setXRot(tnt.getXRot());
        oppenheimer.setYRot(tnt.getYRot());
        oppenheimer.setPos(tnt.position());
        oppenheimer.level().addFreshEntity(oppenheimer);
        tnt.discard();

        ci.cancel();
    }
}
