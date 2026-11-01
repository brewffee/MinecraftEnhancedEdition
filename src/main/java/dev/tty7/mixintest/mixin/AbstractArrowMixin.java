package dev.tty7.mixintest.mixin;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractArrow.class)
public abstract class AbstractArrowMixin {
    @Shadow
    protected int inGroundTime;

    @Inject(method = "tick", at = @At("HEAD"))
    private void despawnGroundArrow(CallbackInfo ci) {
        AbstractArrow arrow = (AbstractArrow) (Object) this;
        if (arrow.getOwner() instanceof Skeleton && inGroundTime >= 40) arrow.discard();
    }

    @Inject(method = "onHitEntity", at = @At("HEAD"))
    private void blessedDamage(EntityHitResult hitResult, CallbackInfo ci) {
        AbstractArrow arrow = (AbstractArrow) (Object) this;
        if (!arrow.entityTags().contains("blessed") || !(hitResult.getEntity() instanceof Player player)) return;

        double hitY = hitResult.getLocation().y;
        if (hitY < player.getY() + player.getBbHeight() * 0.75) return;

        if (!(arrow.level() instanceof ServerLevel level)) return;

        Entity attacker = arrow.getOwner();
        if (attacker instanceof LivingEntity livingAttacker && attacker.isAlive()) {
            livingAttacker.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 120, 0));

            livingAttacker.addEffect(new MobEffectInstance(MobEffects.GLOWING, 120, 0));
        }

        level.sendParticles(
                ParticleTypes.EXPLOSION,
                player.getX(),
                player.getY() + player.getBbHeight() * 0.85,
                player.getZ(),
                12,
                0.5,
                0.5,
                0.5,
                0
        );

        level.playSound(
                null,
                player.blockPosition(),
                SoundEvents.DRAGON_FIREBALL_EXPLODE, SoundSource.HOSTILE, 1.2f, 1.0f
        );

        level.playSound(
                null,
                player.blockPosition(),
                SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 3.3f, level.getRandom().nextFloat() * 0.4f + 0.8f
        );

        Vec3 velocity = arrow.getDeltaMovement();
        player.push(
                velocity.x * 2,
                1.2,
                velocity.z * 2
        );

        ItemStack mainHand = player.getMainHandItem().copy();
        if (!mainHand.isEmpty()) {
            player.setItemInHand(InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY);
            player.drop(mainHand, true);
        }

        ItemStack offHand = player.getOffhandItem().copy();
        if (!offHand.isEmpty()) {
            player.setItemInHand(InteractionHand.OFF_HAND, net.minecraft.world.item.ItemStack.EMPTY);
            player.drop(offHand, true);
        }

    }

}
