package dev.tty7.mixintest.mixin;

import dev.tty7.mixintest.access.EndCrystalStages;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EndCrystal.class)
public abstract class EndCrystalMixin implements EndCrystalStages {
    @Unique
    private boolean mixintest$final = false;

    @Override
    public void mixintest$setFinal(boolean fin) {
        this.mixintest$final = fin;
    }

    @Inject(
        method = "hurtServer",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/boss/enderdragon/EndCrystal;remove(Lnet/minecraft/world/entity/Entity$RemovalReason;)V"
        )
    )
    private void mixintest$spawnNextStage(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        EndCrystal original = (EndCrystal) (Object) this;
        if (mixintest$final) return;

        for (int i = 0; i < 3; i++) {
            int direction = i * (360 / 3);
            double angle = Math.toRadians(direction);

            double x = original.getX() + Math.cos(angle) * 14.0;
            double y = original.getY() + 6;
            double z = original.getZ() + Math.sin(angle) * 14.0;

            EndCrystal crystal = new EndCrystal(level, x, y, z);
            EndCrystalStages access = (EndCrystalStages) (Object) crystal;

            access.mixintest$setFinal(true);

            level.addFreshEntity(crystal);
        }
    }
}