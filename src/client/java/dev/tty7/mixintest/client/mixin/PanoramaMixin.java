package dev.tty7.mixintest.client.mixin;

import net.minecraft.client.renderer.Panorama;
import net.minecraft.util.RandomSource;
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

    @Unique
    private RandomSource random = RandomSource.create();

    @ModifyConstant(method = "extractRenderState", constant = @Constant(floatValue = 0.1F))
    private float spinningSpinming(float constant) {
        if (time-- <= 0) {
            speed = 0.3f + random.nextFloat() * 0.9f;
            time = 20 + random.nextInt(80);
        }

        return speed;
    }
}
