package dev.tty7.minecraftenhancededition.client.mixin;

import dev.tty7.minecraftenhancededition.client.util.ClientUtil;
import net.minecraft.client.renderer.Panorama;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(Panorama.class)
public abstract class PanoramaMixin {
    @Unique
    private int mee$time = 0;

    @Unique
    private float mee$speed = 0.3f;

    @ModifyConstant(method = "extractRenderState", constant = @Constant(floatValue = 0.1f))
    private float mee$spinningSpinming(float constant) {
        if (mee$time-- <= 0) {
            mee$speed = 0.3f + ClientUtil.random.nextFloat() * 0.9f;
            mee$time = 20 + ClientUtil.random.nextInt(80);
        }

        return mee$speed;
    }
}
