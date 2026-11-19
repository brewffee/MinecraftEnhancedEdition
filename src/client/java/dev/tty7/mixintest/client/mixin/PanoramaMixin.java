package dev.tty7.mixintest.client.mixin;

import dev.tty7.mixintest.util.Util;
import net.minecraft.client.renderer.Panorama;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(Panorama.class)
public abstract class PanoramaMixin {
    @Unique
    private int mixintest$time = 0;

    @Unique
    private float mixintest$speed = 0.3f;

    @ModifyConstant(method = "extractRenderState", constant = @Constant(floatValue = 0.1F))
    private float mixintest$spinningSpinming(float constant) {
        if (mixintest$time-- <= 0) {
            mixintest$speed = 0.3f + Util.random.nextFloat() * 0.9f;
            mixintest$time = 20 + Util.random.nextInt(80);
        }

        return mixintest$speed;
    }
}
