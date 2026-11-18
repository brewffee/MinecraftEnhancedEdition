package dev.tty7.mixintest.mixin;

import dev.tty7.mixintest.access.ImpendingDoom;
import dev.tty7.mixintest.access.SuperMario;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin implements ImpendingDoom {
    @Unique
    private int bowser = 12;

    @Unique
    private boolean mixintest$gonnaGetFucked = false;

    @Override
    public boolean mixintest$gonnaGetFucked() {
        return mixintest$gonnaGetFucked;
    }

    @Override
    public void mixintest$setWillGetFucked(boolean fuckage) {
        this.mixintest$gonnaGetFucked = fuckage;
    }

    @Unique
    private DamageSource mixintest$doomer = null;

    @Unique
    public DamageSource mixintest$doomer() {
        return mixintest$doomer;
    }

    @Unique
    public void mixintest$setDoomer(DamageSource fucker) {
        this.mixintest$doomer = fucker;
    }

    @Unique
    private int mixintest$doomCount = 0;

    @Unique
    private int mixintest$doomTimer = 0;

    @Unique
    private boolean mixintest$startDoomTimer = false;

    @Unique
    public int mixintest$doomCount() {
        return mixintest$doomCount;
    }

    @Unique
    public void mixintest$setDoomCount(int count) {
        this.mixintest$doomCount = count;
    }

    @Inject(method = "jumpFromGround", at = @At("TAIL"))
    private void mixintest$longJump(CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (!(entity instanceof Player player)) return;
        SuperMario jump = (SuperMario) player;

        if (!player.isSprinting()) {
            jump.mixintest$setBoings(0);
            jump.mixintest$setTickSinceBoing(1024);
            return;
        }

        if (jump.mixintest$tickSinceBoing() > bowser) {
            jump.mixintest$setBoings(0);
        }

        jump.mixintest$setTickSinceBoing(0);

        int boings = jump.mixintest$getBoings() + 1;
        jump.mixintest$setBoings(boings);

        if (boings < 3) return;

        jump.mixintest$setBoings(0);
        jump.mixintest$setTickSinceBoing(1024);
        jump.mixintest$itsAMe(true);

        Vec3 movement = player.getDeltaMovement();
        Vec3 direction = player.getLookAngle().multiply(1, 0, 1).normalize();

        player.setDeltaMovement(
                movement.x + direction.x * 0.6f,
                movement.y + 0.33f,
                movement.z + direction.z * 0.6f
        );

        player.playSound(SoundEvents.PLAYER_LEVELUP);

    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void marioJumpTimer(CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (!(entity instanceof Player player)) return;
        SuperMario jump = (SuperMario) player;

        jump.mixintest$setTickSinceBoing(
                jump.mixintest$tickSinceBoing() + 1
        );

        if (jump.mixintest$tickSinceBoing() > bowser && jump.mixintest$getBoings() > 0) {
            jump.mixintest$setBoings(0);
        }

        if (!player.onGround()) {
            jump.mixintest$setAirborne(true);
        } else if (jump.mixintest$wasAIrborne()) {
            jump.mixintest$setAirborne(false);
            jump.mixintest$itsAMe(false);
        }
    }

    @Inject(method = "causeFallDamage", at = @At("HEAD"), cancellable = true)
    private void stopThatMario(double fallDistance, float damageModifier, DamageSource damageSource, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (!(entity instanceof ServerPlayer player)) return;
        SuperMario jump = (SuperMario) player;

        if (jump.mixintest$letsAGo()) {
            jump.mixintest$itsAMe(false);
            cir.setReturnValue(false);
        }
    }

    // converts to wither on spawn
    @Inject(method = "applyItemBlocking", at = @At("RETURN"))
    private void rebuttal(ServerLevel level, @NotNull DamageSource source, float damage, @NotNull CallbackInfoReturnable<Float> cir) {
        LivingEntity defender = (LivingEntity) (Object) this;
        float blockedDamage = cir.getReturnValue();

        if (blockedDamage <= 0 || source.is(DamageTypes.THORNS)) {
            return;
        }

        if (defender instanceof Player player) {
            ItemStack shield = player.getUseItem();

            if (shield.is(Items.SHIELD)) {
                player.getCooldowns().addCooldown(shield, 50);
            }
        }
        Entity attacker = source.getEntity();
        if (attacker != null && attacker != defender) {
            attacker.hurtServer(
                    level,
                    attacker.damageSources().thorns(defender),
                    blockedDamage * 1.5f
            );
        }

        float missingHealth = defender.getMaxHealth() - defender.getHealth();
        if (missingHealth > 0) defender.heal(Math.min(blockedDamage, missingHealth));

        float excessHealth = Math.max(0, blockedDamage - missingHealth);
        if (excessHealth > 0 && defender instanceof Player player) {
            int amp = Math.max(0, (int) Math.ceil(excessHealth / 4.0) - 1);
            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 800, amp));
        }
    }

    @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
    private void notYet(ServerLevel level, @NotNull DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        if (!(source.getEntity() instanceof ServerPlayer attacker)) return;

        Registry<@NotNull DamageType> damageTypes = level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE);

        ItemStack heldItem = attacker.getMainHandItem();

        if (!heldItem.is(Items.STICK) || !source.is(DamageTypes.PLAYER_ATTACK)) return;

        LivingEntity entity = (LivingEntity) (Object) this;
        ImpendingDoom doomed = (ImpendingDoom) entity;
        doomed.mixintest$setWillGetFucked(true);
        doomed.mixintest$setDoomCount(doomed.mixintest$doomCount() + 1);

        DamageSource newSource = new DamageSource(damageTypes.getOrThrow(DamageTypes.LIGHTNING_BOLT));
        doomed.mixintest$setDoomer(newSource);

        System.out.println("hit by tha stick ");
        cir.cancel();
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void kaboom(CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        ImpendingDoom doomed = (ImpendingDoom) entity;

        if (!doomed.mixintest$gonnaGetFucked() || entity.level().isClientSide()) return;
        ServerLevel level = (ServerLevel) entity.level();

        if (entity.getRandom().nextInt(300) == 0) {
            mixintest$startDoomTimer = true;
            mixintest$doomTimer = 10;
        }

        if (mixintest$doomTimer > 0 && mixintest$startDoomTimer) mixintest$doomTimer--;
        if (mixintest$doomTimer == 0 && mixintest$startDoomTimer) {
            int doomCount = doomed.mixintest$doomCount() - 1;
            doomed.mixintest$setDoomCount(doomCount);

            entity.hurtServer(level, doomed.mixintest$doomer(), 6f);

            BlockPos pos = entity.getOnPos();
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level, EntitySpawnReason.BUCKET);
            if (bolt != null) {
                bolt.moveOrInterpolateTo(new Vec3(pos.getX(), pos.getY(), pos.getZ()));
                bolt.setVisualOnly(true);
                level.addFreshEntity(bolt);
            }

            if (doomCount == 0) {
                doomed.mixintest$setWillGetFucked(false);
                doomed.mixintest$setDoomer(null);
                mixintest$startDoomTimer = false;
            }
            mixintest$doomTimer = 5;
        }
    }

    @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
    private void dontHurtThePigsBro(ServerLevel level, @NotNull DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (source.is(DamageTypes.IN_WALL) && entity instanceof Pig pig && pig.isNoAi()) cir.cancel();
    }

    @Inject(method = "die", at = @At("HEAD"))
    private void drowning(@NotNull DamageSource source, CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        Level level = entity.level();
        if (source.is(DamageTypes.DROWN) && !(entity instanceof Zombie) && !level.isClientSide()) {
            Drowned drowned = EntityType.DROWNED.spawn((ServerLevel) level, entity.blockPosition(), EntitySpawnReason.NATURAL);
            if (drowned != null) level.addFreshEntity(drowned);
        }
    }
}