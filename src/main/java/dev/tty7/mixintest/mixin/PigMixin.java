package dev.tty7.mixintest.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Pig.class)
public abstract class PigMixin {
    @Unique
    private static boolean mixintest$isValidPlayerTarget(final LivingEntity target) {
        return target instanceof Player player && !player.isCreative() && !player.isSpectator() && player.level().getDifficulty() != Difficulty.PEACEFUL;
    }

    @Unique
    private boolean mixintest$isAngryAt(final LivingEntity entity, final ServerLevel level) {
        Pig pig = (Pig) (Object) this;
        return (mixintest$isValidPlayerTarget(entity) && entity == pig.getLastAttacker());
    }

    @Inject(method = "registerGoals", at = @At("HEAD"), cancellable = true)
    private void mixintest$imAngryAsFuck(@NotNull CallbackInfo ci) {
        Pig pig = (Pig) (Object) this;
        MobAccessor mob = (MobAccessor) pig;

        mob.mixintest$goalSelector().addGoal(8, new LookAtPlayerGoal(pig, Player.class, 8.0F));
        mob.mixintest$goalSelector().addGoal(8, new RandomLookAroundGoal(pig));
        mob.mixintest$goalSelector().addGoal(3, new MeleeAttackGoal(pig, 1.0, false));
        mob.mixintest$goalSelector().addGoal(7, new WaterAvoidingRandomStrollGoal(pig, 1.0));

        mob.mixintest$targetSelector().addGoal(1, new HurtByTargetGoal(pig).setAlertOthers());
        mob.mixintest$targetSelector().addGoal(3, new NearestAttackableTargetGoal<>(pig, AbstractVillager.class, false));
        mob.mixintest$targetSelector().addGoal(3, new NearestAttackableTargetGoal<>(pig, IronGolem.class, true));
        mob.mixintest$targetSelector().addGoal(5, new NearestAttackableTargetGoal<>(pig, Turtle.class, 10, true, false, Turtle.BABY_ON_LAND_SELECTOR));

        mob.mixintest$targetSelector().addGoal(2, new NearestAttackableTargetGoal<>(pig, Player.class, 10, true, false, this::mixintest$isAngryAt));

        ci.cancel();
    }

    @Inject(method = "createAttributes", at = @At("RETURN"))
    private static void mixintest$gotHands(@NotNull CallbackInfoReturnable<AttributeSupplier.Builder> cir) {
        cir.getReturnValue().add(Attributes.ATTACK_DAMAGE, 3.5);
    }
}
