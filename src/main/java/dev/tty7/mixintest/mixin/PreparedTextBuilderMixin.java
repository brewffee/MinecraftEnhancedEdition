package dev.tty7.mixintest.mixin;

import net.minecraft.util.ARGB;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.client.gui.Font$PreparedTextBuilder")
public abstract class PreparedTextBuilderMixin {
    @Inject(method = "getTextColor", at = @At("RETURN"), cancellable = true)
    private void imGrene(@NotNull CallbackInfoReturnable<Integer> cir) {
        int original = cir.getReturnValue();

        cir.setReturnValue(ARGB.color(ARGB.alpha(original), 0x55FF55));
    }
}