package dev.tty7.mixintest.client.mixin;

import dev.tty7.mixintest.util.Util;
import net.minecraft.client.gui.render.GuiRenderer;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(GuiRenderer.class)
public abstract class GuiRendererMixin {
    @Unique
    private float mixintest$xDir = 0;

    @Unique
    private float mixintest$yDir = 0;

    @Unique
    private int mixintest$time = 0;

    @ModifyArgs(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/CubeMap;render(FF)V"
        )
    )
    private void mixintest$panorama(@NotNull Args args) {
        if (mixintest$time-- <= 0) {
            mixintest$xDir = Util.random.nextFloat() * 2 - 1;
            mixintest$yDir = Util.random.nextFloat() * 2 - 1;
            mixintest$time = 20 + Util.random.nextInt(210);
        }

        float rotXArg = args.get(1);
        float rotYArg = args.get(1);

        args.set(0, rotXArg * mixintest$xDir);
        args.set(1, rotYArg * mixintest$yDir);
    }
}
