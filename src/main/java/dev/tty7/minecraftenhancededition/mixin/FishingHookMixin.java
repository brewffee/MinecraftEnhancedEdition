package dev.tty7.minecraftenhancededition.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(FishingHook.class)
public abstract class FishingHookMixin {
    @ModifyConstant(method = "pullEntity", constant = @Constant(doubleValue = 0.1))
    private double mee$godlikeStrength(double constant) {
        return 0.8;
    }

    @Redirect(
        method = "retrieve",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"
        )
    )
    private boolean mee$HESREAL(Level instance, Entity entity) {
        if (entity instanceof ItemEntity itemEntity) {
            ItemStack stack = itemEntity.getItem();

            EntityType<?> fish = null;

            if (stack.is(Items.COD)) {
                fish = EntityType.COD;
            } else if (stack.is(Items.SALMON)) {
                fish = EntityType.SALMON;
            } else if (stack.is(Items.TROPICAL_FISH)) {
                fish = EntityType.TROPICAL_FISH;
            } else if (stack.is(Items.PUFFERFISH)) {
                fish = EntityType.PUFFERFISH;
            } else if (stack.is(Items.POTION)) {
                fish = EntityType.SPLASH_POTION;
            }

            if (fish != null) {
                Entity theFish = fish.create(instance, EntitySpawnReason.BUCKET);
                if (theFish != null) {
                    theFish.setPos(itemEntity.getX(), itemEntity.getY(), itemEntity.getZ());
                    theFish.setDeltaMovement(itemEntity.getDeltaMovement().multiply(1.2, 1.6, 1.2));

                    return instance.addFreshEntity(theFish);
                }
            }
        }

        return instance.addFreshEntity(entity);
    }
}
