package dev.tty7.minecraftenhancededition.mixin;

import dev.tty7.minecraftenhancededition.access.DeadBoat;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(VehicleEntity.class)
public abstract class VehicleEntityMixin {
    @Inject(method = "hurtServer", at = @At("HEAD"))
    private void mee$getHurter(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        VehicleEntity vehicle = (VehicleEntity) (Object) this;
        if (!(vehicle instanceof AbstractBoat boat) || !(source.getEntity() instanceof Player player)) return;
        DeadBoat deadBoat = (DeadBoat) boat;
        deadBoat.mee$setHurter(player);
    }

    @Inject(method = "destroy(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/Item;)V", at = @At("HEAD"), cancellable = true)
    private void mee$cheatDeath(ServerLevel level, Item dropItem, CallbackInfo ci) {
        VehicleEntity vehicle = (VehicleEntity) (Object) this;
        if (!(vehicle instanceof AbstractBoat boat)) return;

        DeadBoat deadBoat = (DeadBoat) boat;
        if (deadBoat.mee$willBDyin()) return;

        if (deadBoat.mee$getDeathProgress(0) > 0) {
            ci.cancel();
            return;
        }

        deadBoat.mee$setBoat(dropItem);
        deadBoat.mee$startDyin();

        ci.cancel();
    }
}
