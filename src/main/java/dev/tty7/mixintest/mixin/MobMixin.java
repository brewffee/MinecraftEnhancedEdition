package dev.tty7.mixintest.mixin;

import dev.tty7.mixintest.entity.FunnyGuy;
import dev.tty7.mixintest.entity.SpookyGuy;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public abstract class MobMixin {

    // converts to wither on spawn
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void thisIsMyTrueStrength(CallbackInfo ci) {
        Mob mob = (Mob) (Object) this;
        if (mob.level().isClientSide()) return;

        if (mob instanceof Skeleton skeleton && skeleton.entityTags().contains("marked_for_death")) {
            System.out.println("gonna become death");

            becomeDeath(skeleton);
            ci.cancel();
        }

        if (mob instanceof WitherSkeleton skeleton && skeleton.entityTags().contains("marked_for_life")) {
            System.out.println("gonna become life");

            becomeLife(skeleton);
            ci.cancel();
        }
    }

    @Unique
    private void becomeDeath(@NotNull Skeleton skeleton) {
        skeleton.entityTags().remove("marked_for_death");
        System.out.println("becoming death");

        WitherSkeleton theBetterOne = EntityType.WITHER_SKELETON.create(skeleton.level(), EntitySpawnReason.BUCKET);
        if (theBetterOne == null) return;

        theBetterOne.addTag(SpookyGuy.ID);
        theBetterOne.setXRot(skeleton.getXRot());
        theBetterOne.setYRot(skeleton.getYRot());
        theBetterOne.setPos(skeleton.position());
        theBetterOne.level().addFreshEntity(theBetterOne);

        skeleton.discard();
    }

    @Unique
    private void becomeLife(@NotNull WitherSkeleton skeleton) {
        skeleton.entityTags().remove("marked_for_life");
        System.out.println("becoming life");

        Skeleton theMeanOne = EntityType.SKELETON.create(skeleton.level(), EntitySpawnReason.BUCKET);
        if (theMeanOne == null) return;

        theMeanOne.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BOW));
        theMeanOne.setArrowCount(25565);
        theMeanOne.addTag(FunnyGuy.ID);
        theMeanOne.setXRot(skeleton.getXRot());
        theMeanOne.setYRot(skeleton.getYRot());
        theMeanOne.setPos(skeleton.position());
        theMeanOne.level().addFreshEntity(theMeanOne);

        skeleton.discard();
    }
}
