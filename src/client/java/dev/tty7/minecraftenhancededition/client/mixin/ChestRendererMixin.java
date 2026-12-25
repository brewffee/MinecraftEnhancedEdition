package dev.tty7.minecraftenhancededition.client.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.tty7.minecraftenhancededition.util.StateList;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import static dev.tty7.minecraftenhancededition.util.Groups.SNOW_BLOCKS;

@Mixin(ChestRenderer.class)
public abstract class ChestRendererMixin {
    @ModifyArg(
        method = "extractRenderState(Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/client/renderer/blockentity/state/ChestRenderState;FLnet/minecraft/world/phys/Vec3;Lnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/blockentity/ChestRenderer;getChestMaterial(Lnet/minecraft/world/level/block/entity/BlockEntity;Z)Lnet/minecraft/client/renderer/blockentity/state/ChestRenderState$ChestMaterialType;"
        ),
        index = 1
    )
    private boolean mee$chestnuts(boolean xmasTextures, @Local(argsOnly = true, name = "blockEntity") @NotNull BlockEntity blockEntity) {
        if (blockEntity.getLevel() == null) return xmasTextures;

        BlockPos pos = blockEntity.getBlockPos();
        Level level = blockEntity.getLevel();

        return new StateList(level).findAllNeighbors(pos).getStates().stream().anyMatch(state -> SNOW_BLOCKS.contains(state.getBlock()));
    }
}
