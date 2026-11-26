package dev.tty7.mixintest.mixin;

import dev.tty7.mixintest.entity.Skeletons;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.SpectralArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractSkeleton.class)
public abstract class AbstractSkeletonMixin {
    @Inject(method = "finalizeSpawn", at = @At("HEAD"))
    private void mixintest$thisIsMyTrueStrength(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason spawnReason, SpawnGroupData groupData, CallbackInfoReturnable<SpawnGroupData> cir) {
        AbstractSkeleton abstractSkeleton = (AbstractSkeleton) (Object) this;

        if (abstractSkeleton.getType() == EntityType.SKELETON && (spawnReason == EntitySpawnReason.NATURAL || spawnReason == EntitySpawnReason.SPAWN_ITEM_USE)) {
            System.out.println("marking for death!!");
            abstractSkeleton.entityTags().add("marked_for_death");
        }

        if (abstractSkeleton.getType() == EntityType.WITHER_SKELETON && (spawnReason == EntitySpawnReason.NATURAL || spawnReason == EntitySpawnReason.SPAWN_ITEM_USE)) {
            System.out.println("marking for life!!");
            abstractSkeleton.entityTags().add("marked_for_life");
        }
    }

    @Shadow
    protected abstract AbstractArrow getArrow(ItemStack projectile, float power, ItemStack firingWeapon);

    @Inject(method = "performRangedAttack", at = @At("HEAD"), cancellable = true)
    private void mixintest$splitShotRicochetMeta(LivingEntity target, float power, CallbackInfo ci) {
        AbstractSkeleton skeleton = (AbstractSkeleton) (Object) this;
        if (!skeleton.entityTags().contains(Skeletons.FUNNY_GUY) || skeleton.level().isClientSide()) return;

        ItemStack bow = skeleton.getItemBySlot(EquipmentSlot.MAINHAND);
        ItemStack projectile = skeleton.getProjectile(bow);

        // dir towards target
        double dx = target.getX() - skeleton.getX();
        double dy = target.getY(1.0 / 3.0);
        double dz = target.getZ() - skeleton.getZ();

        double[] splitshot = { -20, -10, 0, 10, 20 };
        for (double split: splitshot) {
            double radians = Math.toRadians(split);
            double x = dx * Math.cos(radians) - dz * Math.sin(radians);
            double z = dz * Math.cos(radians) + dx * Math.sin(radians);

            AbstractArrow arrow;

            if (split == 0) {
                arrow = new SpectralArrow(
                        skeleton.level(),
                        skeleton,
                        Items.SPECTRAL_ARROW.getDefaultInstance(),
                        bow
                );
                arrow.setOwner(skeleton);
                arrow.setGlowingTag(true);
                arrow.entityTags().add("blessed");
            } else {
                arrow = getArrow(projectile, power, bow);
            }

            double distance = Math.sqrt(x * x + z * z);
            double y = dy - arrow.getY() + distance * 0.2;

            ItemStack arrowStack = split == 0
                    ? Items.SPECTRAL_ARROW.getDefaultInstance()
                    : projectile;
            Projectile.spawnProjectileUsingShoot(
                    arrow, (ServerLevel) skeleton.level(), arrowStack, x, y, z, 1.6f, 0f
            );
        }

        skeleton.playSound(SoundEvents.SKELETON_SHOOT, 1.0F, 1.0F / (skeleton.getRandom().nextFloat() * 0.4F + 0.8F));
        ci.cancel();
    }

    @Inject(method = "getAttackInterval", at = @At("RETURN"), cancellable = true)
    private void mixintest$fireRateBonus(@NotNull CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(4);
    }

    @Inject(method = "getHardAttackInterval", at = @At("RETURN"), cancellable = true)
    private void mixintest$fireRateBonusTwo(@NotNull CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(1);
    }
}
