package dev.tty7.minecraftenhancededition.mixin;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.monster.Giant;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Giant.class)
public abstract class GiantMixin {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void mee$hesBack(EntityType<@NotNull Giant> type, Level level, CallbackInfo ci) {
        Giant giant = (Giant) (Object) this;

        MobAccessor mob = (MobAccessor) giant;

        mob.mee$goalSelector().addGoal(8, new LookAtPlayerGoal(giant, Player.class, 8));
        mob.mee$goalSelector().addGoal(8, new RandomLookAroundGoal(giant));
        mob.mee$goalSelector().addGoal(2, new SpearUseGoal<>(giant, 1, 1, 10, 2));
        mob.mee$goalSelector().addGoal(3, new MeleeAttackGoal(giant, 1, false));
        mob.mee$goalSelector().addGoal(7, new WaterAvoidingRandomStrollGoal(giant, 1));

        mob.mee$targetSelector().addGoal(1, new HurtByTargetGoal(giant).setAlertOthers(ZombifiedPiglin.class));
        mob.mee$targetSelector().addGoal(2, new NearestAttackableTargetGoal<>(giant, Player.class, true));
        mob.mee$targetSelector().addGoal(3, new NearestAttackableTargetGoal<>(giant, AbstractVillager.class, false));
        mob.mee$targetSelector().addGoal(3, new NearestAttackableTargetGoal<>(giant, IronGolem.class, true));
        mob.mee$targetSelector().addGoal(5, new NearestAttackableTargetGoal<>(giant, Turtle.class, 10, true, false, Turtle.BABY_ON_LAND_SELECTOR));
    }
}
