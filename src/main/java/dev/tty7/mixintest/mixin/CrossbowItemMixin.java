package dev.tty7.mixintest.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CrossbowItem.class)
public abstract class CrossbowItemMixin {

    @Invoker("tryLoadProjectiles")
    @SuppressWarnings("UnusedReturnValue")
    protected static boolean mixintest$tryLoadProjectiles(LivingEntity shooter, ItemStack heldItem) {
        throw new AssertionError();
    };

    @Inject(method = "getChargeDuration", at = @At("HEAD"), cancellable = true)
    private static void mixintest$instaCharge(ItemStack crossbow, LivingEntity user, @NotNull CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(0);
    }

    @Inject(method = "shootProjectile", at = @At("TAIL"))
    private void mixintest$bullets(LivingEntity livingEntity, @NotNull Projectile projectileEntity, int index, float power, float uncertainty, float angle, @Nullable LivingEntity targetOverride, CallbackInfo ci) {
        projectileEntity.setDeltaMovement(projectileEntity.getDeltaMovement().scale(6));
        if (projectileEntity instanceof AbstractArrow arrow) arrow.setBaseDamage(1);
    }

    @Inject(method = "performShooting", at = @At("TAIL"))
    private void mixintest$automatic(Level level, LivingEntity shooter, InteractionHand hand, ItemStack weapon, float power, float uncertainty, LivingEntity targetOverride, CallbackInfo ci) {
        if (!(level instanceof ServerLevel)) return;
        mixintest$tryLoadProjectiles(shooter, weapon);
    }
}
