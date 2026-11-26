package dev.tty7.mixintest.mixin;

import dev.tty7.mixintest.entity.Skeletons;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collections;
import java.util.Set;

@Mixin(Mob.class)
public abstract class MobMixin {
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void mixintest$thisIsMyTrueStrength(CallbackInfo ci) {
        Mob mob = (Mob) (Object) this;
        if (mob.level().isClientSide()) return;

        if ((mob instanceof AbstractSkeleton skeleton)) {
            Set<String> tags = skeleton.entityTags();

            if (Collections.disjoint(tags, Skeletons.MARKS)) return;

            if (Skeletons.createSkeleton(skeleton, tags)) {
                System.out.println("worked");
                ci.cancel();
            } else {
                System.out.println("did not worked");
            }
        }
    }
}
