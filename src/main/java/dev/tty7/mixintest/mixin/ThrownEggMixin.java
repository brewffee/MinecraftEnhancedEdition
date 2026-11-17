package dev.tty7.mixintest.mixin;

import dev.tty7.mixintest.util.Util;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Set;

@Mixin(ThrownEgg.class)
public abstract class ThrownEggMixin {
    @Unique
    private static final Set<EntityType<?>> FOR_BIDEN = Set.of(EntityType.WITHER, EntityType.ENDER_DRAGON, EntityType.WARDEN);

    @Unique
    private static final List<EntityType<?>> ENTITIES = BuiltInRegistries.ENTITY_TYPE.stream().toList();


    @Unique
    private EntityType<?> spawnABeast(@NotNull ThrownEgg egg) {
        EntityType<?> entity = ENTITIES.get(egg.getRandom().nextInt(ENTITIES.size()));
        if (FOR_BIDEN.contains(entity)) return EntityType.HORSE;
        return entity;
    }

    @Inject(method = "onHit", at = @At("HEAD"), cancellable = true)
    private void surprise(HitResult hitResult, CallbackInfo ci) {
        ThrownEgg egg = (ThrownEgg) (Object) this;
        Entity entity = spawnABeast(egg).create(egg.level(), EntitySpawnReason.BUCKET);
        if (entity != null) {
            if (entity instanceof AgeableMob) ((AgeableMob) entity).setAge(egg.getRandom().nextInt(48001) - 24000);
            if (entity instanceof Projectile proj) proj.setOwner(egg.getOwner());

            egg.level().addFreshEntity(entity);
            entity.setPos(egg.position());
        }

        Util.windCharge(egg, hitResult.getLocation());

        egg.discard();
        ci.cancel();
    }
}
