package dev.tty7.minecraftenhancededition.mixin;

import dev.tty7.minecraftenhancededition.payload.MissilePayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.BowItem;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BowItem.class)
public abstract class BowItemMixin {
    // they spelled it wrong lmaoooo!!!!!!
    @Inject(method = "shootProjectile", at = @At("TAIL"))
    private void mee$followArrow(LivingEntity shooter, Projectile projectileEntity, int index, float power, float uncertainty, float angle, @Nullable LivingEntity targetOverrride, CallbackInfo ci) {
        if (!(shooter instanceof ServerPlayer player)) return;
        if (!(projectileEntity instanceof AbstractArrow arrow)) return;

        ServerPlayNetworking.send(player, new MissilePayload(arrow.getId()));
    }
}