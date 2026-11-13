package dev.tty7.mixintest.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnderChestBlock.class)
public abstract class EnderChestBlockMixin {
    @Unique
    private boolean mixintest$openingThatMan = false;

    @Inject(method = "useWithoutItem", at = @At("HEAD"), cancellable = true)
    private void boom(BlockState state, @NotNull Level level, BlockPos pos, Player player, BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir) {
        if (level.isClientSide() || mixintest$openingThatMan) return;
        ServerLevel serverLevel = (ServerLevel) level;

        boolean succeeded = false;
        for (int i = 0; i < 32; ++i) {
            BlockPos dest = pos.offset(
                    serverLevel.getRandom().nextInt(32 + 1) - 16,
                    serverLevel.getRandom().nextInt(16 + 1) - 8,
                    serverLevel.getRandom().nextInt(32 + 1) - 16
            );

            BlockPos below = dest.below();

            if (serverLevel.isEmptyBlock(dest) && state.canSurvive(serverLevel, dest) && !serverLevel.isEmptyBlock(below)) {
                if (serverLevel.setBlock(dest, state, 3)) {
                    succeeded = true;
                    serverLevel.removeBlock(pos, false);

                    serverLevel.sendParticles(
                            ParticleTypes.PORTAL,
                            pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                            12,
                            0.6, 0.6, 0.6,
                            0
                    );

                    serverLevel.playSound(null, dest, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 1.0f, 1.0f);

                    BlockHitResult newHit = new BlockHitResult(
                            Vec3.atCenterOf(dest),
                            hitResult.getDirection(),
                            dest,
                            hitResult.isInside()
                    );

                    mixintest$openingThatMan = true;
                    try {
                        state.useWithoutItem(serverLevel, player, newHit);
                    } finally {
                        mixintest$openingThatMan = false;
                    }

                    cir.setReturnValue(InteractionResult.SUCCESS);
                    break;
                }
            }
        }

        if (!succeeded) {
            serverLevel.destroyBlock(pos, false);
            serverLevel.playSound(null, pos, SoundEvents.GLASS_BREAK, SoundSource.BLOCKS, 1.2f, 1.0f);
            serverLevel.playSound(null, pos, SoundEvents.PILLAGER_CELEBRATE, SoundSource.BLOCKS, 1.2f, 1.0f);
        }

        cir.setReturnValue(InteractionResult.SUCCESS);
    }
}
