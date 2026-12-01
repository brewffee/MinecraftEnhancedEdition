package dev.tty7.minecraftenhancededition.mixin;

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
    private void mee$shawarma(@NotNull ServerLevel level, SoundSource soundSource, ItemStack tool, CallbackInfo ci) {
        Sheep sheep = (Sheep) (Object) this;
        sheep.playSound(SoundEvents.SHEEP_SHEAR);

        for (int i = 0; i < sheep.getRandom().nextInt(1, 4); i++) {
            ItemEntity entity = sheep.spawnAtLocation(level, new ItemStack(Items.MUTTON), 1);
            if (entity != null) {
                entity.setDeltaMovement(
                    entity.getDeltaMovement()
                        .add(
                            (sheep.getRandom().nextFloat() - sheep.getRandom().nextFloat()) * 0.1,
                            sheep.getRandom().nextFloat() * 0.05,
                            (sheep.getRandom().nextFloat() - sheep.getRandom().nextFloat()) * 0.1
                        )
                );
            }
        }

        sheep.setSheared(true);
        ci.cancel();
    }
}
