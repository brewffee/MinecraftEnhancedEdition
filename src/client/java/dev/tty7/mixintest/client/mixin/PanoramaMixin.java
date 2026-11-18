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
    private int time = 0;

    @Unique
    private float speed = 0.3f;

    @ModifyConstant(method = "extractRenderState", constant = @Constant(floatValue = 0.1F))
    private float spinningSpinming(float constant) {
        if (time-- <= 0) {
            speed = 0.3f + Util.random.nextFloat() * 0.9f;
            time = 20 + Util.random.nextInt(80);
        }

        return speed;
    }
}
