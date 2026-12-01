package dev.tty7.minecraftenhancededition.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.screens.LoadingOverlay;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LoadingOverlay.class)
public abstract class LoadingOverlayMixin {
    @ModifyExpressionValue(
        method = "extractProgressBar",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/gui/screens/LoadingOverlay;currentProgress:F",
            opcode = Opcodes.GETFIELD
        )
    )
    private float mee$loadCorrectly(float original) {
        return 1 - original;
    }
}
