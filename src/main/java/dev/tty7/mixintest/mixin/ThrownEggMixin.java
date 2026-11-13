package dev.tty7.mixintest.mixin;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg;
import net.minecraft.world.phys.HitResult;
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
    private EntityType<?> spawnABeast() {
        List<EntityType<?>> entities = BuiltInRegistries.ENTITY_TYPE.stream().toList();

        ThrownEgg egg = (ThrownEgg) (Object) this;
        EntityType<?> entity = entities.get(egg.getRandom().nextInt(entities.size()));

        if (FOR_BIDEN.contains(entity)) return EntityType.HORSE;
        return entity;
    }

    @Inject(method = "onHit", at = @At("HEAD"), cancellable = true)
    private void surprise(HitResult hitResult, CallbackInfo ci) {
        ThrownEgg egg = (ThrownEgg) (Object) this;
        Entity entity = spawnABeast().create(egg.level(), EntitySpawnReason.BUCKET);
        if (entity != null) {
            egg.level().addFreshEntity(entity);

            if (entity instanceof AgeableMob) ((AgeableMob) entity).setAge(egg.getRandom().nextInt(48001) - 24000);
            entity.setPos(egg.position());
        }

        egg.discard();
        ci.cancel();
    }
}
