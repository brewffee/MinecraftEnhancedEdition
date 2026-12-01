package dev.tty7.minecraftenhancededition.mixin;

import dev.tty7.minecraftenhancededition.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChestBlock.class)
public abstract class ChestBlockMixin {
    @Inject(method = "useWithoutItem", at = @At("HEAD"))
    private void mee$boom(BlockState state, @NotNull Level level, BlockPos pos, Player player, BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir) {
        if (level.isClientSide()) return;
        ServerLevel serverLevel = (ServerLevel) level;

        serverLevel.sendParticles(
            ParticleTypes.EXPLOSION,
            pos.getX() + 0.5,
            pos.getY() + 0.5,
            pos.getZ() + 0.5,
            12,
            0.5, 0.5, 0.5,
            0
        );

        Util.playSound(serverLevel, pos, SoundEvents.DRAGON_FIREBALL_EXPLODE, SoundSource.HOSTILE, 1.2f);
        Util.playSound(serverLevel, pos, SoundEvents.GLASS_BREAK, SoundSource.BLOCKS, 1.2f);
        Util.playSound(serverLevel, pos, SoundEvents.PILLAGER_CELEBRATE, SoundSource.BLOCKS, 1.2f);

        serverLevel.destroyBlock(pos, true, player);
    }
}
