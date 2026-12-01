package dev.tty7.minecraftenhancededition.client.mixin;

import dev.tty7.minecraftenhancededition.client.access.BoatDeathRenderState;
import net.minecraft.client.renderer.entity.state.BoatRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(BoatRenderState.class)
public abstract class BoatRenderStateMixin implements BoatDeathRenderState {
    @Unique
    private float mee$deathTime = 0;

    @Unique @Override
    public void mee$setDeathTime(float time) {
        mee$deathTime = time;
    }

    @Unique @Override
    public float mee$getDeathTime() {
        return mee$deathTime;
    }
}
