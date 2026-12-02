package dev.tty7.minecraftenhancededition.mixin;

import dev.tty7.minecraftenhancededition.util.Groups;
import dev.tty7.minecraftenhancededition.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static dev.tty7.minecraftenhancededition.MinecraftEnhancedEdition.LOGGER;

@Mixin(Villager.class)
public abstract class VillagerMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void mee$evilEvilGriefing(CallbackInfo ci) {
        Villager villager = (Villager) (Object) this;
        Level level = villager.level();

        if (!(level instanceof ServerLevel serverLevel)) return;

        if (Util.randomChance(villager, 62)) {
            villager.setXRot(Util.randomFloat(villager) * 170 - 90);
        }

        if (Util.randomChance(villager, 50)) {
            HitResult hit = villager.pick(5, 0, false);
            LOGGER.info("hit type " + hit.getType());

            if (hit.getType() == HitResult.Type.BLOCK) {
                BlockPos pos = ((BlockHitResult) hit).getBlockPos();
                BlockState state = level.getBlockState(pos);

                if (!Groups.WORKSTATIONS.contains(state.getBlock()) && !state.is(BlockTags.BEDS) && state.getBlock().defaultDestroyTime() >= 0) {
                    level.destroyBlock(pos, true, villager);
                }
            } else {
                Vec3 start = villager.getEyePosition();
                Vec3 vec = villager.getViewVector(1);
                Vec3 end = start.add(vec.scale(5));

                AABB box = villager.getBoundingBox().expandTowards(vec.scale(5)).inflate(1);
                EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(villager, start, end, box, Entity::isPickable, 25);

                if (entityHit != null) {
                    LOGGER.info("ehit");
                    Entity target = entityHit.getEntity();
                    if (target instanceof LivingEntity livingEntity) {
                        villager.doHurtTarget(serverLevel, livingEntity);
                    }
                }
            }
        }
    }

    @Inject(method = "finalizeSpawn", at = @At("TAIL"))
    private void mee$littleMan(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason spawnReason, SpawnGroupData groupData, @NotNull CallbackInfoReturnable<SpawnGroupData> cir) {
        Villager villager = (Villager) (Object) this;
        AttributeInstance scale = villager.getAttribute(Attributes.SCALE);
        if (scale != null) scale.setBaseValue(1 + (Util.randomDouble() - 0.5) * 0.8);
    }

    @Inject(method = "createAttributes", at = @At("RETURN"))
    private static void mee$gotHands(@NotNull CallbackInfoReturnable<AttributeSupplier.Builder> cir) {
        cir.getReturnValue().add(Attributes.ATTACK_DAMAGE, 2);
        cir.getReturnValue().add(Attributes.SCALE, 1);
    }
}
