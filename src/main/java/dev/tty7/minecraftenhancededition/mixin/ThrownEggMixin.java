package dev.tty7.minecraftenhancededition.mixin;

import dev.tty7.minecraftenhancededition.util.Groups;
import dev.tty7.minecraftenhancededition.util.Util;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(ThrownEgg.class)
public abstract class ThrownEggMixin {
    @Unique
    private EntityType<?> mee$spawnABeast() {
        EntityType<?> entity = Util.randomEntry(Groups.ALL_ENTITIES);
        if (Groups.FOR_BIDEN.contains(entity)) return EntityType.HORSE;
        return entity;
    }

    @Inject(method = "onHit", at = @At("HEAD"), cancellable = true)
    private void mee$surprise(HitResult hitResult, CallbackInfo ci) {
        ThrownEgg egg = (ThrownEgg) (Object) this;
        Entity entity = mee$spawnABeast().create(egg.level(), EntitySpawnReason.BUCKET);
        if (entity != null) {
            if (entity instanceof AgeableMob) ((AgeableMob) entity).setAge(egg.getRandom().nextInt(48001) - 24000);
            if (entity instanceof Projectile proj) proj.setOwner(egg.getOwner());
            if (entity instanceof ItemEntity ie) ie.setItem(new ItemStack(Util.randomEntry(Groups.ALL_ITEMS)));
            if (entity instanceof Slime slime) slime.setSize(egg.getRandom().nextInt(127) + 1, true);
            if (entity instanceof Sheep sheep) sheep.setColor(Util.randomEntry(List.of(DyeColor.values())));

            entity.setYRot(egg.getRandom().nextFloat() * 360);
            entity.setPos(egg.position());

            egg.level().addFreshEntity(entity);
        }

        Util.windCharge(egg, hitResult.getLocation());

        egg.discard();
        ci.cancel();
    }
}
