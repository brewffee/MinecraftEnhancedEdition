package dev.tty7.minecraftenhancededition.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.player.AbstractClientPlayer;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static dev.tty7.minecraftenhancededition.MinecraftEnhancedEdition.LOGGER;

@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerMixin {
    @Unique
    private static boolean mee$willScale = false;

    @Unique
    private static int mee$scale = -1;

    @Unique
    private static int mee$change = 0;

    @Inject(method = "getFieldOfViewModifier", at = @At("RETURN"))
    private void mee$immersiveGraphics(boolean firstPerson, float effectScale, @NotNull CallbackInfoReturnable<Float> cir) {
        float mod = cir.getReturnValue();
        int change = mod < 0.8 ? 1 : mod > 1.266 ? -1 : 0;
        LOGGER.debug("modifier {} change {}", mod, change);

        if (change == mee$change) return;
        mee$change = change;

        if (change == -1 || change == 1) {
            mee$changeScale(change);
        } else if (mee$willScale) {
            Minecraft.getInstance().options.guiScale().set(mee$scale);
            mee$willScale = false;
        }
    }

    @Unique
    private static void mee$changeScale(int by) {
        Minecraft mc = Minecraft.getInstance();
        OptionInstance<@NotNull Integer> scale = mc.options.guiScale();
        int current = scale.get();
        int next = current + by;

        if (current == 0) /*scale is auto*/ return;
        if (next < 1 || next > 3) return;

        if (!mee$willScale) {
            mee$scale = current;
            mee$willScale = true;
        }

        scale.set(next);
    }
}
