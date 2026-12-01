package dev.tty7.minecraftenhancededition.mixin;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.level.block.SoundType;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Horse.class)
public abstract class HorseMixin {
    @Inject(method = "playGallopSound", at = @At("HEAD"), cancellable = true)
    private void mee$steppingMadAsFFuck(@NotNull SoundType soundType, @NotNull CallbackInfo ci) {
        Horse horse = (Horse) (Object) this;
        horse.playSound(SoundEvents.HORSE_ANGRY, soundType.getVolume() * 0.6f, soundType.getPitch());

        horse.ejectPassengers();
        ci.cancel();
    }

    @Inject(method = { "getAmbientSound", "getDeathSound", "getHurtSound" }, at = @At("HEAD"), cancellable = true)
    private void mee$getMadAsFuckNoiseDude(@NotNull CallbackInfoReturnable<SoundEvent> cir) {
        cir.setReturnValue(SoundEvents.HORSE_ANGRY);
    }

    @Inject(method = "getAngrySound", at = @At("HEAD"), cancellable = true)
    private void mee$No(@NotNull CallbackInfoReturnable<SoundEvent> cir) {
        cir.setReturnValue(SoundEvents.HORSE_DEATH);
    }

    @Inject(method = "mobInteract", at = @At("HEAD"))
    private void mee$interact(@NotNull CallbackInfoReturnable<SoundEvent> cir) {
        Horse horse = (Horse) (Object) this;
        horse.playSound(SoundEvents.HORSE_ANGRY);
    }
}
