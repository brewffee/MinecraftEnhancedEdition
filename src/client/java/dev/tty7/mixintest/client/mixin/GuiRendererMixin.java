package dev.tty7.mixintest.client.mixin;

import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(GuiRenderer.class)
public abstract class GuiRendererMixin {
    @Unique
    private float xDir = 0;

    @Unique
    private float yDir = 0;

    @Unique
    private int time = 0;

    @Unique
    private RandomSource random = RandomSource.create();

    @ModifyArgs(
            method = "render",
            at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/client/renderer/CubeMap;render(FF)V"
            )
    )
    private void render2(@NotNull Args args) {
        if (time-- <= 0) {
            xDir = random.nextFloat() * 2 - 1;
            yDir = random.nextFloat() * 2 - 1;
            time = 20 + random.nextInt(210);
        }

        float rotXArg = args.get(1);
        float rotYArg = args.get(1);

        args.set(0, rotXArg * xDir);
        args.set(1, rotYArg * yDir);
    }
}
