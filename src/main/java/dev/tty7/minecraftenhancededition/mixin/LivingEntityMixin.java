package dev.tty7.minecraftenhancededition.mixin;

import dev.tty7.minecraftenhancededition.access.ImpendingDoom;
import dev.tty7.minecraftenhancededition.access.SuperMario;
import dev.tty7.minecraftenhancededition.access.TeslaDamage;
import dev.tty7.minecraftenhancededition.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

import static dev.tty7.minecraftenhancededition.MinecraftEnhancedEdition.LOGGER;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin implements ImpendingDoom, TeslaDamage {
    @Unique
    private final int mee$bowser = 12;

    @Unique
    private boolean mee$gonnaGetFucked = false;

    @Override
    public boolean mee$gonnaGetFucked() {
        return mee$gonnaGetFucked;
    }

    @Override
    public void mee$setWillGetFucked(boolean fuckage) {
        this.mee$gonnaGetFucked = fuckage;
    }

    @Unique
    private DamageSource mee$doomer = null;

    @Unique
    public DamageSource mee$doomer() {
        return mee$doomer;
    }

    @Unique
    public void mee$setDoomer(DamageSource fucker) {
        this.mee$doomer = fucker;
    }

    @Unique
    private int mee$doomCount = 0;

    @Unique
    private int mee$doomTimer = 0;

    @Unique
    private boolean mee$startDoomTimer = false;

    @Unique
    public int mee$doomCount() {
        return mee$doomCount;
    }

    @Unique
    public void mee$setDoomCount(int count) {
        this.mee$doomCount = count;
    }

    @Inject(method = "jumpFromGround", at = @At("TAIL"))
    private void mee$longJump(CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (!(entity instanceof Player player)) return;
        SuperMario jump = (SuperMario) player;

        if (!player.isSprinting()) {
            jump.mee$setBoings(0);
            jump.mee$setTickSinceBoing(1024);
            return;
        }

        if (jump.mee$tickSinceBoing() > mee$bowser) {
            jump.mee$setBoings(0);
        }

        jump.mee$setTickSinceBoing(0);

        int boings = jump.mee$getBoings() + 1;
        jump.mee$setBoings(boings);

        if (boings < 3) return;

        jump.mee$setBoings(0);
        jump.mee$setTickSinceBoing(1024);
        jump.mee$itsAMe(true);

        Vec3 direction = player.getLookAngle().multiply(1, 0, 1).normalize();

        player.addDeltaMovement(new Vec3(
            direction.x * 0.6,
            0.33,
            direction.z * 0.6
        ));

        player.playSound(SoundEvents.PLAYER_LEVELUP);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void mee$marioJumpTimer(CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (!(entity instanceof Player player)) return;
        SuperMario jump = (SuperMario) player;

        jump.mee$setTickSinceBoing(jump.mee$tickSinceBoing() + 1);

        if (jump.mee$tickSinceBoing() > mee$bowser && jump.mee$getBoings() > 0) {
            jump.mee$setBoings(0);
        }

        if (!player.onGround()) {
            jump.mee$setAirborne(true);
        } else if (jump.mee$wasAIrborne()) {
            jump.mee$setAirborne(false);
            jump.mee$itsAMe(false);
        }
    }

    @Inject(method = "causeFallDamage", at = @At("HEAD"), cancellable = true)
    private void mee$stopThatMario(double fallDistance, float damageModifier, DamageSource damageSource, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (!(entity instanceof ServerPlayer player)) return;
        SuperMario jump = (SuperMario) player;

        if (jump.mee$letsAGo()) {
            jump.mee$itsAMe(false);
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "applyItemBlocking", at = @At("RETURN"))
    private void mee$rebuttal(ServerLevel level, @NotNull DamageSource source, float damage, @NotNull CallbackInfoReturnable<Float> cir) {
        LivingEntity defender = (LivingEntity) (Object) this;
        float blockedDamage = cir.getReturnValue();

        if (blockedDamage <= 0 || source.is(DamageTypes.THORNS)) return;

        if (defender instanceof Player player) {
            ItemStack item = player.getUseItem();
            if (item.is(Items.SHIELD)) player.getCooldowns().addCooldown(item, 50);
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
    private void mee$notYet(ServerLevel level, @NotNull DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        if (!(source.getEntity() instanceof ServerPlayer attacker)) return;

        Registry<@NotNull DamageType> damageTypes = level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE);

        ItemStack heldItem = attacker.getMainHandItem();

        if (!heldItem.is(Items.STICK) || !source.is(DamageTypes.PLAYER_ATTACK)) return;

        LivingEntity entity = (LivingEntity) (Object) this;
        ImpendingDoom doomed = (ImpendingDoom) entity;
        doomed.mee$setWillGetFucked(true);
        doomed.mee$setDoomCount(doomed.mee$doomCount() + 1);

        DamageSource newSource = new DamageSource(damageTypes.getOrThrow(DamageTypes.LIGHTNING_BOLT));
        doomed.mee$setDoomer(newSource);

        LOGGER.debug("hit by tha stick ");
        cir.setReturnValue(false);
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void mee$kaboom(CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        ImpendingDoom doomed = (ImpendingDoom) entity;

        if (!doomed.mee$gonnaGetFucked() || entity.level().isClientSide()) return;
        ServerLevel level = (ServerLevel) entity.level();

        if (Util.randomChance(entity, 300)) {
            mee$startDoomTimer = true;
            mee$doomTimer = 10;
        }

        if (mee$doomTimer > 0 && mee$startDoomTimer) mee$doomTimer--;
        if (mee$doomTimer == 0 && mee$startDoomTimer) {
            int doomCount = doomed.mee$doomCount() - 1;
            doomed.mee$setDoomCount(doomCount);

            entity.hurtServer(level, doomed.mee$doomer(), 6);

            BlockPos pos = entity.getOnPos();
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level, EntitySpawnReason.BUCKET);
            if (bolt != null) {
                bolt.moveOrInterpolateTo(new Vec3(pos));
                bolt.setVisualOnly(true);
                level.addFreshEntity(bolt);
            }

            if (doomCount == 0) {
                doomed.mee$setWillGetFucked(false);
                doomed.mee$setDoomer(null);
                mee$startDoomTimer = false;
            }
            mee$doomTimer = 5;
        }
    }

    @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
    private void mee$dontHurtThePigsBro(ServerLevel level, @NotNull DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (source.is(DamageTypes.IN_WALL) && entity instanceof Pig pig && pig.isNoAi()) cir.cancel();
    }

    @Inject(method = "die", at = @At("HEAD"))
    private void mee$drowning(@NotNull DamageSource source, CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        Level level = entity.level();
        if (source.is(DamageTypes.DROWN) && !(entity instanceof Zombie) && !level.isClientSide()) {
            EntityType.DROWNED.spawn((ServerLevel) level, entity.blockPosition(), EntitySpawnReason.NATURAL);
        }
    }

    @Unique
    private boolean mee$teslaHit = false;

    @Unique
    private float mee$teslaDmg = 0;

    @Override
    public void mee$setTeslaDmg(float damage) {
        this.mee$teslaDmg = damage;
    }

    @Inject(method = "hurtServer", at = @At("HEAD"))
    private void mee$teslaBullets(ServerLevel level, @NotNull DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity entity = (LivingEntity) (Object) this;
        Entity attacker = source.getEntity();
        if (!(attacker instanceof LivingEntity livingAttacker) || mee$teslaHit) return;
        if (!livingAttacker.getItemInHand(InteractionHand.MAIN_HAND).toString().contains("copper")) return;

        mee$teslaHit = true;
        mee$teslaDmg = damage * 0.5f;

        List<LivingEntity> nearby = level.getEntitiesOfClass(
            LivingEntity.class,
            entity.getBoundingBox().inflate(6),
            other -> other != entity && other != livingAttacker && other.distanceToSqr(entity) <= 36
        );

        for (LivingEntity other: nearby) {
            if (Util.randomBool(entity)) {
                ((TeslaDamage) other).mee$setTeslaDmg(damage * 0.5f);
                other.addTag("mark_for_tesla");
            }
        }

        mee$teslaHit = false;
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void mee$procTesla(CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (!entity.entityTags().contains("mark_for_tesla") || !(entity.level() instanceof ServerLevel serverLevel)) return;

        if (Util.randomChance(entity, 4)) {
            Registry<@NotNull DamageType> damageTypes = serverLevel.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE);
            entity.hurtServer(serverLevel, new DamageSource(damageTypes.getOrThrow(DamageTypes.MAGIC)), mee$teslaDmg);

            double x = entity.getX();
            double y = entity.getY();
            double z = entity.getZ();

            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, x, y, z, 12, 0.3, 0.3, 0.3, 1);
            serverLevel.sendParticles(ParticleTypes.END_ROD, x, y, z, 4, 0.2, 0.3, 0.2, 0.4);
            serverLevel.sendParticles(ParticleTypes.CRIT, x, y, z, 6, 0.2, 0.2, 0.2, 0.3);

            entity.removeTag("mark_for_tesla");
        }
    }

    @Inject(method = "hurtServer", at = @At("RETURN"))
    private void mee$tooSharp(ServerLevel level, @NotNull DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        if (!(source.getEntity() instanceof Player attacker) || !cir.getReturnValue()) return;

        ItemStack weapon = attacker.getMainHandItem();
        Holder<@NotNull Enchantment> sharpness = attacker.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SHARPNESS);

        if (EnchantmentHelper.getItemEnchantmentLevel(sharpness, weapon) > 0) attacker.hurtServer(level, source, damage / 3f);
    }
}
