package dev.tty7.mixintest.mixin;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Set;

import static net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge.EXPLOSION_DAMAGE_CALCULATOR;

@Mixin(ThrownEgg.class)
public abstract class ThrownEggMixin {
    @Unique
    private static final Set<EntityType<?>> FOR_BIDEN = Set.of(EntityType.WITHER, EntityType.ENDER_DRAGON, EntityType.WARDEN);

    @Unique
    private EntityType<?> spawnABeast() {
        List<EntityType<?>> entities = BuiltInRegistries.ENTITY_TYPE.stream().toList();

        ThrownEgg egg = (ThrownEgg) (Object) this;
        EntityType<?> entity = entities.get(egg.getRandom().nextInt(entities.size()));

        if (FOR_BIDEN.contains(entity)) return EntityType.HORSE;
        return entity;
    }

    @Unique
    private void awesomeExplode(@NotNull Vec3 pos) {
        ThrownEgg proj = (ThrownEgg) (Object) this;

        proj.level().explode(
                proj,
                null,
                EXPLOSION_DAMAGE_CALCULATOR,
                pos.x(), pos.y(), pos.z(),
                1.2F,
                false,
                Level.ExplosionInteraction.TRIGGER,
                ParticleTypes.GUST_EMITTER_SMALL,
                ParticleTypes.GUST_EMITTER_LARGE,
                WeightedList.of(),
                SoundEvents.WIND_CHARGE_BURST
        );
    }

    @Inject(method = "onHit", at = @At("HEAD"), cancellable = true)
    private void surprise(HitResult hitResult, CallbackInfo ci) {
        ThrownEgg egg = (ThrownEgg) (Object) this;
        Entity entity = spawnABeast().create(egg.level(), EntitySpawnReason.BUCKET);
        if (entity != null) {
            egg.level().addFreshEntity(entity);

            if (entity instanceof AgeableMob) ((AgeableMob) entity).setAge(egg.getRandom().nextInt(48001) - 24000);
            if (entity instanceof ThrownEnderpearl pearl) pearl.setOwner(egg.getOwner());

            entity.setPos(egg.position());
        }

        this.awesomeExplode(hitResult.getLocation());
        egg.discard();
        ci.cancel();
    }
}
