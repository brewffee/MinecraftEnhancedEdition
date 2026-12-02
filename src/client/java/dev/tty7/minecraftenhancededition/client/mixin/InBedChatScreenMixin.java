package dev.tty7.minecraftenhancededition.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.screens.InBedChatScreen;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InBedChatScreen.class)
public abstract class InBedChatScreenMixin {
    @Unique
    private static boolean mee$goingUp = true;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void mee$whosThat(String initial, boolean isDraft, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        OptionInstance<@NotNull Integer> fov = mc.options.fov();
        int fovValue = fov.get();

        if (fovValue >= 110) mee$goingUp = false;
        else if (fovValue <= 30) mee$goingUp = true;

        fov.set(fovValue + (mee$goingUp ? 1 : -1));
    }

}
