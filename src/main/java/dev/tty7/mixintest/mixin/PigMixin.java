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
    private static boolean isValidPlayerTarget(final LivingEntity target) {
        return target instanceof Player player && !player.isCreative() && !player.isSpectator() && player.level().getDifficulty() != Difficulty.PEACEFUL;
    }

    @Unique
    private boolean isAngryAt(final LivingEntity entity, final ServerLevel level) {
        Pig pig = (Pig) (Object) this;
        return (isValidPlayerTarget(entity) && entity == pig.getLastAttacker());
    }

    @Inject(method = "registerGoals", at = @At("HEAD"), cancellable = true)
    private void imAngryAsFuck(@NotNull CallbackInfo ci) {
        Pig pig = (Pig) (Object) this;
        MobAccessor mob = (MobAccessor) pig;

        mob.goalSelector().addGoal(8, new LookAtPlayerGoal(pig, Player.class, 8.0F));
        mob.goalSelector().addGoal(8, new RandomLookAroundGoal(pig));
        mob.goalSelector().addGoal(3, new MeleeAttackGoal(pig, 1.0, false));
        mob.goalSelector().addGoal(7, new WaterAvoidingRandomStrollGoal(pig, 1.0));

        mob.targetSelector().addGoal(1, new HurtByTargetGoal(pig).setAlertOthers());
        mob.targetSelector().addGoal(3, new NearestAttackableTargetGoal<>(pig, AbstractVillager.class, false));
        mob.targetSelector().addGoal(3, new NearestAttackableTargetGoal<>(pig, IronGolem.class, true));
        mob.targetSelector().addGoal(5, new NearestAttackableTargetGoal<>(pig, Turtle.class, 10, true, false, Turtle.BABY_ON_LAND_SELECTOR));

        //

        mob.goalSelector().addGoal(2, new MeleeAttackGoal(pig, 1.0, false));
        mob.goalSelector().addGoal(7, new WaterAvoidingRandomStrollGoal(pig, 1.0));
        mob.targetSelector().addGoal(1, new HurtByTargetGoal(pig).setAlertOthers());
        mob.targetSelector().addGoal(2, new NearestAttackableTargetGoal<>(pig, Player.class, 10, true, false, this::isAngryAt));

        ci.cancel();
    }

    @Inject(method = "createAttributes", at = @At("RETURN"))
    private static void gotHands(@NotNull CallbackInfoReturnable<AttributeSupplier.Builder> cir) {
        cir.getReturnValue().add(Attributes.ATTACK_DAMAGE, 4.0);
    }
}
