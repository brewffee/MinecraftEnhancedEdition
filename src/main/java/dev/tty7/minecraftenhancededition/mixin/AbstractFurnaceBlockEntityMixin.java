package dev.tty7.minecraftenhancededition.mixin;

import dev.tty7.minecraftenhancededition.util.StateList;
import dev.tty7.minecraftenhancededition.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class AbstractFurnaceBlockEntityMixin {
    @Inject(method = "serverTick", at = @At("HEAD"))
    private static void burnItAll(ServerLevel level, BlockPos pos, BlockState state, @NotNull AbstractFurnaceBlockEntity entity, CallbackInfo ci) {
        AbstractFurnaceBlockEntityAccessor furnace = (AbstractFurnaceBlockEntityAccessor) entity;
        if (furnace.mee$litTimeRemaining() > 0 && Util.randomChance(level, 128)) {
            BlockPos p = new StateList(level).findAllNeighbors(pos).filterAir().filterGrounded().getRandomPos();
            level.setBlock(p, Blocks.FIRE.defaultBlockState(), 3);
        }
    }
}
