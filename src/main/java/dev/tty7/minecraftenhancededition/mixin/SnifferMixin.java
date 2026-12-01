package dev.tty7.minecraftenhancededition.mixin;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Sniffer.class)
public abstract class SnifferMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void mee$imSecretlyAMonster(EntityType<? extends @NotNull Animal> type, Level level, CallbackInfo ci) {
        Sniffer sneefor = (Sniffer) (Object) this;
        MobAccessor sneef = (MobAccessor) sneefor;

        sneef.mee$goalSelector().removeAllGoals(_ -> true);
        sneef.mee$goalSelector().addGoal(0, new FloatGoal(sneefor));
        sneef.mee$goalSelector().addGoal(4, new MeleeAttackGoal(sneefor, 1, true));
        sneef.mee$goalSelector().addGoal(5, new WaterAvoidingRandomStrollGoal(sneefor, 0.4));
        sneef.mee$goalSelector().addGoal(6, new LookAtPlayerGoal(sneefor, Player.class, 6));
        sneef.mee$goalSelector().addGoal(10, new LookAtPlayerGoal(sneefor, Mob.class, 8));

        sneef.mee$targetSelector().removeAllGoals(_ -> true);
        sneef.mee$targetSelector().addGoal(2, new HurtByTargetGoal(sneefor, Raider.class).setAlertOthers());
        sneef.mee$targetSelector().addGoal(3, new NearestAttackableTargetGoal<>(sneefor, Player.class, true));
        sneef.mee$targetSelector().addGoal(4, new NearestAttackableTargetGoal<>(sneefor, AbstractVillager.class, true, (target, _) -> !target.isBaby()));
        sneef.mee$targetSelector().addGoal(4, new NearestAttackableTargetGoal<>(sneefor, IronGolem.class, true));
    }

    @Inject(method = "createAttributes", at = @At("RETURN"))
    private static void mee$gotHands(@NotNull CallbackInfoReturnable<AttributeSupplier.Builder> cir) {
        cir.getReturnValue().add(Attributes.ATTACK_DAMAGE, 3.5);
        cir.getReturnValue().add(Attributes.MOVEMENT_SPEED, 0.4);
    }
}
