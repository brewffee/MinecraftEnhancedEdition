package dev.tty7.mixintest.client.mixin;

import dev.tty7.mixintest.client.access.BoatDeathRenderState;
import net.minecraft.client.renderer.entity.state.BoatRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(BoatRenderState.class)
public abstract class BoatRenderStateMixin implements BoatDeathRenderState {

    @Unique
    private float mixintest$deathTime = 0;

    @Unique
    @Override
    public void mixintest$setDeathTime(float time) {
        mixintest$deathTime = time;
    }

    @Unique
    @Override
    public float mixintest$getDeathTime() {
        return mixintest$deathTime;
    }
}