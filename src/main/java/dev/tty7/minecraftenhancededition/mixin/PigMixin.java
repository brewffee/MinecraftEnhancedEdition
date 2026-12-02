package dev.tty7.minecraftenhancededition.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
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
    private static boolean mee$isValidPlayerTarget(final LivingEntity target) {
        return target instanceof Player player && !player.isCreative() && !player.isSpectator() && player.level().getDifficulty() != Difficulty.PEACEFUL;
    }

    @Unique
    private boolean mee$isAngryAt(final LivingEntity entity, final ServerLevel level) {
        Pig pig = (Pig) (Object) this;
        return (mee$isValidPlayerTarget(entity) && entity == pig.getLastAttacker());
    }

    @Inject(method = "registerGoals", at = @At("HEAD"), cancellable = true)
    private void mee$imAngryAsFuck(@NotNull CallbackInfo ci) {
        Pig pig = (Pig) (Object) this;
        MobAccessor mob = (MobAccessor) pig;

        mob.mee$goalSelector().addGoal(8, new LookAtPlayerGoal(pig, Player.class, 8));
        mob.mee$goalSelector().addGoal(8, new RandomLookAroundGoal(pig));
        mob.mee$goalSelector().addGoal(3, new MeleeAttackGoal(pig, 1, false));
        mob.mee$goalSelector().addGoal(7, new WaterAvoidingRandomStrollGoal(pig, 1));

        mob.mee$goalSelector().addGoal(3, new TemptGoal(pig, 1.25, i -> i.is(ItemTags.PIG_FOOD), false));
        mob.mee$goalSelector().addGoal(2, new BreedGoal(pig, 1.0));
        mob.mee$goalSelector().addGoal(0, new FloatGoal(pig));

        mob.mee$targetSelector().addGoal(1, new HurtByTargetGoal(pig).setAlertOthers());
        mob.mee$targetSelector().addGoal(3, new NearestAttackableTargetGoal<>(pig, AbstractVillager.class, false));
        mob.mee$targetSelector().addGoal(3, new NearestAttackableTargetGoal<>(pig, IronGolem.class, true));
        mob.mee$targetSelector().addGoal(5, new NearestAttackableTargetGoal<>(pig, Turtle.class, 10, true, false, Turtle.BABY_ON_LAND_SELECTOR));

        mob.mee$targetSelector().addGoal(2, new NearestAttackableTargetGoal<>(pig, Player.class, 10, true, false, this::mee$isAngryAt));

        ci.cancel();
    }

    @Inject(method = "createAttributes", at = @At("RETURN"))
    private static void mee$gotHands(@NotNull CallbackInfoReturnable<AttributeSupplier.Builder> cir) {
        cir.getReturnValue().add(Attributes.ATTACK_DAMAGE, 3.5);
    }
}
