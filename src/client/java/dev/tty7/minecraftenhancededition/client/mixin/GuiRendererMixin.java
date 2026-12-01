package dev.tty7.minecraftenhancededition.client.mixin;

import dev.tty7.minecraftenhancededition.client.util.ClientUtil;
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
    private float mee$xDir = 0;

    @Unique
    private float mee$yDir = 0;

    @Unique
    private int mee$time = 0;

    @ModifyArgs(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/CubeMap;render(FF)V"
        )
    )
    private void mee$panorama(@NotNull Args args) {
        if (mee$time-- <= 0) {
            mee$xDir = ClientUtil.random.nextFloat() * 2 - 1;
            mee$yDir = ClientUtil.random.nextFloat() * 2 - 1;
            mee$time = 20 + ClientUtil.random.nextInt(210);
        }

        float rotXArg = args.get(1);
        float rotYArg = args.get(1);

        args.set(0, rotXArg * mee$xDir);
        args.set(1, rotYArg * mee$yDir);
    }
}
