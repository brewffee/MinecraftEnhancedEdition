package dev.tty7.minecraftenhancededition.mixin;

import dev.tty7.minecraftenhancededition.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.cow.AbstractCow;
import net.minecraft.world.entity.animal.cow.CowSoundVariants;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractCow.class)
public abstract class AbstractCowMixin {
    @Inject(method = "mobInteract", at = @At("HEAD"))
    private void mee$skinnedAlive(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        AbstractCow cow = (AbstractCow) (Object) this;
        Level level = cow.level();
        if (cow.entityTags().contains("sheared") || !(level instanceof ServerLevel serverLevel)) return;

        cow.playSound(SoundEvents.SHEEP_SHEAR);

        for (int i = 0; i < cow.getRandom().nextInt(1, 6); i++) {
            ItemEntity entity = cow.spawnAtLocation(serverLevel, new ItemStack(Items.LEATHER), 1);
            if (entity != null) {
                entity.addDeltaMovement(new Vec3(
                    (Util.randomFloat(cow) - Util.randomFloat(cow)) * 0.4,
                    Util.randomFloat(cow) * 0.1,
                    (Util.randomFloat(cow) - Util.randomFloat(cow)) * 0.4
                ));
            }
        }

        cow.hurtServer(serverLevel, player.damageSources().playerAttack(player), 0.001f);
        cow.entityTags().add("sheared");
    }

    @Inject(method = { "getAmbientSound", "getDeathSound", "getHurtSound" }, at = @At("HEAD"), cancellable = true)
    private void mee$getMadAsFuckNoiseDude(@NotNull CallbackInfoReturnable<SoundEvent> cir) {
        cir.setReturnValue(SoundEvents.COW_SOUNDS.get(CowSoundVariants.SoundSet.CLASSIC).hurtSound().value());
    }

    @Inject(method = "playStepSound", at = @At("HEAD"), cancellable = true)
    private void mee$steppingMadAsFFuck(BlockPos pos, BlockState blockState, @NotNull CallbackInfo ci) {
        AbstractCow cow = (AbstractCow) (Object) this;
        cow.playSound(SoundEvents.COW_SOUNDS.get(CowSoundVariants.SoundSet.CLASSIC).hurtSound().value(), 0.8f, 1f);
        ci.cancel();
    }

    @Unique
    private static boolean mee$isValidPlayerTarget(final LivingEntity target) {
        return target instanceof Player player && !player.isCreative() && !player.isSpectator() && player.level().getDifficulty() != Difficulty.PEACEFUL;
    }

    @Unique
    private boolean mee$isAngryAt(final LivingEntity entity, final ServerLevel level) {
        AbstractCow cow = (AbstractCow) (Object) this;
        if (entity instanceof Player) {
            return (mee$isValidPlayerTarget(entity) && entity == cow.getLastAttacker());
        } else {
            return entity == cow.getLastAttacker();
        }
    }

    @Inject(method = "registerGoals", at = @At("HEAD"), cancellable = true)
    private void mee$imAngryAsFuck(@NotNull CallbackInfo ci) {
        AbstractCow cow = (AbstractCow) (Object) this;
        MobAccessor mob = (MobAccessor) cow;

        mob.mee$goalSelector().addGoal(4, new FollowParentGoal(cow, 1.25));
        mob.mee$goalSelector().addGoal(8, new LookAtPlayerGoal(cow, Player.class, 8));
        mob.mee$goalSelector().addGoal(8, new RandomLookAroundGoal(cow));
        mob.mee$goalSelector().addGoal(3, new MeleeAttackGoal(cow, 1, false));
        mob.mee$goalSelector().addGoal(7, new WaterAvoidingRandomStrollGoal(cow, 1));

        mob.mee$goalSelector().addGoal(3, new TemptGoal(cow, 1.25, i -> i.is(ItemTags.COW_FOOD), false));
        mob.mee$goalSelector().addGoal(2, new BreedGoal(cow, 1.0));
        mob.mee$goalSelector().addGoal(0, new FloatGoal(cow));

        mob.mee$targetSelector().addGoal(1, new HurtByTargetGoal(cow).setAlertOthers());
        mob.mee$targetSelector().addGoal(2, new NearestAttackableTargetGoal<>(cow, LivingEntity.class, 10, true, false, this::mee$isAngryAt));

        ci.cancel();
    }

    @Inject(method = "createAttributes", at = @At("RETURN"))
    private static void mee$gotHands(@NotNull CallbackInfoReturnable<AttributeSupplier.Builder> cir) {
        cir.getReturnValue().add(Attributes.ATTACK_DAMAGE, 2.5);
        cir.getReturnValue().add(Attributes.MOVEMENT_SPEED, 0.4);
    }
}
