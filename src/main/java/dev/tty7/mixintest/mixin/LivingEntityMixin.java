package dev.tty7.mixintest.mixin;

import dev.tty7.mixintest.entity.FunnyGuy;
import dev.tty7.mixintest.entity.SpookyGuy;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    // converts to wither on spawn
    @Inject(method = "applyItemBlocking", at = @At("RETURN"), cancellable = true)
    private void rebuttal(ServerLevel level, @NotNull DamageSource source, float damage, CallbackInfoReturnable<Float> cir) {
        LivingEntity defender = (LivingEntity) (Object) this;
        float blockedDamage = cir.getReturnValue();

        if (blockedDamage <= 0 || source.is(DamageTypes.THORNS)) {
            return;
        }

        if (defender instanceof Player player && defender.getUseItem().is(Items.SHIELD)) {
            ItemStack shield = player.getUseItem();
            player.getCooldowns().addCooldown(shield, 100);
        }

        Entity attacker = source.getEntity();
        if (attacker != null && attacker != defender) {
            attacker.hurtServer(
                    level,
                    attacker.damageSources().thorns(defender),
                    blockedDamage * 1.4f
            );
        }

        float missingHealth = defender.getMaxHealth() - defender.getHealth();
        if (missingHealth > 0) {
            defender.heal(Math.min(blockedDamage, missingHealth));
        }

        float excessHealth = Math.max(0, blockedDamage - missingHealth);
        if (excessHealth > 0 && defender instanceof Player player) {
            int amp = Math.max(0, (int) Math.ceil(excessHealth / 4.0) - 1);
            player.addEffect(new MobEffectInstance(
                    MobEffects.ABSORPTION,
                    800,
                    amp
            ));
        }

        defender.heal(blockedDamage);
    }
}
