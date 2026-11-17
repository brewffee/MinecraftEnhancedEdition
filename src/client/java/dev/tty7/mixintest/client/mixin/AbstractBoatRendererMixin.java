package dev.tty7.mixintest.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.tty7.mixintest.access.DeadBoat;
import dev.tty7.mixintest.client.access.BoatDeathRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.AbstractBoatRenderer;
import net.minecraft.client.renderer.entity.state.BoatRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractBoatRenderer.class)
public abstract class AbstractBoatRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/vehicle/boat/AbstractBoat;Lnet/minecraft/client/renderer/entity/state/BoatRenderState;F)V", at = @At("TAIL"))
    private void mixintest$extractDeathTime(AbstractBoat entity, BoatRenderState state, float partialTicks, CallbackInfo ci) {
        float deathTime = ((DeadBoat) entity).mixintest$getDeathProgress(partialTicks);
        ((BoatDeathRenderState) state).mixintest$setDeathTime(deathTime);
    }

    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/BoatRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At("TAIL"))
    private void mixintest$submitDeathRays(BoatRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera, CallbackInfo ci) {
        float deathTime = ((BoatDeathRenderState) state).mixintest$getDeathTime();
        if (deathTime <= 0) return;
        poseStack.pushPose();
        //poseStack.translate(0, -1, -2);
        EnderDragonRendererInvoker.mixintest$submitRays(poseStack, deathTime, submitNodeCollector, RenderTypes.dragonRays());
        EnderDragonRendererInvoker.mixintest$submitRays(poseStack, deathTime, submitNodeCollector, RenderTypes.dragonRaysDepth());
        poseStack.popPose();
    }
}