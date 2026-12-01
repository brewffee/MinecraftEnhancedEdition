package dev.tty7.minecraftenhancededition.mixin;

import dev.tty7.minecraftenhancededition.access.FakeDrowning;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.CombatTracker;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CombatTracker.class)
public abstract class CombatTrackerMixin {
    @Accessor("mob")
    abstract LivingEntity mee$getMob();

    @Inject(method = "getDeathMessage", at = @At("HEAD"), cancellable = true)
    private void mee$oops(CallbackInfoReturnable<Component> cir) {
        LivingEntity entity = mee$getMob();

        if (entity instanceof Player player && ((FakeDrowning) player).mee$isDefinitelyIsFakingThatShit()) {
            cir.setReturnValue(Component.translatable("death.fell.accident.water", player.getDisplayName()));
        }
    }
}
