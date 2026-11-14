package dev.tty7.mixintest.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Sheep.class)
public abstract class SheepMixin {
    @Inject(method = "shear", at = @At("HEAD"), cancellable = true)
    private void shawarma(@NotNull ServerLevel level, SoundSource soundSource, ItemStack tool, CallbackInfo ci) {
        Sheep sheep = (Sheep) (Object) this;
        level.playSound(null, sheep, SoundEvents.SHEEP_SHEAR, soundSource, 1.0F, 1.0F);

        for (int i = 0; i < sheep.getRandom().nextInt(1, 4); i++) {
            ItemEntity entity = sheep.spawnAtLocation(level, new ItemStack(Items.MUTTON), 1.0F);
            if (entity != null) {
                entity.setDeltaMovement(
                    entity.getDeltaMovement()
                        .add(
                            (sheep.getRandom().nextFloat() - sheep.getRandom().nextFloat()) * 0.1F,
                            sheep.getRandom().nextFloat() * 0.05F,
                            (sheep.getRandom().nextFloat() - sheep.getRandom().nextFloat()) * 0.1F
                        )
                );
            }
        }

        sheep.setSheared(true);
        ci.cancel();
    }

}
