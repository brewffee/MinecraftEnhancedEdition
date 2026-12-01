package dev.tty7.minecraftenhancededition.mixin;

import dev.tty7.minecraftenhancededition.access.EndCrystalStages;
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
    private boolean mee$final = false;

    @Override
    public void mee$setFinal(boolean fin) {
        this.mee$final = fin;
    }

    @Inject(
        method = "hurtServer",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/boss/enderdragon/EndCrystal;remove(Lnet/minecraft/world/entity/Entity$RemovalReason;)V"
        )
    )
    private void mee$spawnNextStage(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        EndCrystal original = (EndCrystal) (Object) this;
        if (mee$final) return;

        for (int i = 0; i < 3; i++) {
            int direction = i * (360 / 3);
            double angle = Math.toRadians(direction);

            double x = original.getX() + Math.cos(angle) * 14;
            double y = original.getY() + 6;
            double z = original.getZ() + Math.sin(angle) * 14;

            EndCrystal crystal = new EndCrystal(level, x, y, z);

            @SuppressWarnings("DataFlowIssue")
            EndCrystalStages access = (EndCrystalStages) crystal;

            access.mee$setFinal(true);

            level.addFreshEntity(crystal);
        }
    }
}
