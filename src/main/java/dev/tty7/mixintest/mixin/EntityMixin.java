package dev.tty7.mixintest.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin {
    @Inject(method = "ejectPassengers", at = @At("HEAD"))
    private void mixintest$steppingMadAsFFuck(CallbackInfo ci) {
        Entity entity = (Entity) (Object) this;
        if (entity instanceof AbstractHorse horse && !horse.isTamed()) {

            for (Entity passenger: horse.getPassengers()) {
                Vec3 horseAngle = horse.getLookAngle().multiply(-1.6, 0, -1.6);
                passenger.setDeltaMovement(horseAngle.x, 1.8f, horseAngle.y);
            }
            System.out.println("She mad asf");
        }
    }
}
