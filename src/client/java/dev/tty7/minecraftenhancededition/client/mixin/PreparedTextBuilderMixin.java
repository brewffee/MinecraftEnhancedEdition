package dev.tty7.minecraftenhancededition.client.mixin;

import net.minecraft.util.ARGB;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.client.gui.Font$PreparedTextBuilder")
public abstract class PreparedTextBuilderMixin {
    @Inject(method = "getTextColor", at = @At("RETURN"), cancellable = true)
    private void mee$imGrene(@NotNull CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(ARGB.color(ARGB.alpha(cir.getReturnValue()), 0x55FF55));
    }
}