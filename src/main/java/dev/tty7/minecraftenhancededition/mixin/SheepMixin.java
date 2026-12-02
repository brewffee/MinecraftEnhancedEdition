package dev.tty7.minecraftenhancededition.mixin;

import dev.tty7.minecraftenhancededition.util.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Sheep.class)
public abstract class SheepMixin {
    @Inject(method = "finalizeSpawn", at = @At("HEAD"))
    private void mee$prideMonth(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason spawnReason, SpawnGroupData groupData, CallbackInfoReturnable<SpawnGroupData> cir) {
        Sheep sheep = (Sheep) (Object) this;
        if (Util.randomChance(sheep, 3)) {
            sheep.setCustomName(Component.literal("jeb_")); // too hard idc
            sheep.setCustomNameVisible(false); // doesnt work
        }
    }

    @Inject(method = "isFood", at = @At("HEAD"), cancellable = true)
    private void mee$greedyFucker(ItemStack itemStack, @NotNull CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(true);
    }

    @Inject(method = "shear", at = @At("HEAD"), cancellable = true)
    private void mee$shawarma(@NotNull ServerLevel level, SoundSource soundSource, ItemStack tool, CallbackInfo ci) {
        Sheep sheep = (Sheep) (Object) this;
        sheep.playSound(SoundEvents.SHEEP_SHEAR);

        for (int i = 0; i < sheep.getRandom().nextInt(1, 4); i++) {
            ItemEntity entity = sheep.spawnAtLocation(level, new ItemStack(Items.MUTTON), 1);
            if (entity != null) {
                entity.addDeltaMovement(new Vec3(
                    (Util.randomFloat(sheep) - Util.randomFloat(sheep)) * 0.1,
                    Util.randomFloat(sheep) * 0.05,
                    (Util.randomFloat(sheep) - Util.randomFloat(sheep)) * 0.1
                ));
            }
        }

        sheep.setSheared(true);
        ci.cancel();
    }
}
