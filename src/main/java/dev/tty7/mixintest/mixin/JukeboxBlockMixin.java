package dev.tty7.mixintest.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static net.minecraft.world.level.block.JukeboxBlock.HAS_RECORD;

@Mixin(JukeboxBlock.class)
public abstract class JukeboxBlockMixin {
    @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
    private void brokenAssCD(ItemStack itemStack, @NotNull BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir) {
        if (state.getValue(HAS_RECORD)) {
           cir.setReturnValue(InteractionResult.TRY_WITH_EMPTY_HAND);
        }

        if (level.isClientSide()) return;
        if (level.getRandom().nextInt(20) == 0) {
            level.destroyBlock(pos, false);
            level.playSound(
                    null,
                    pos.getX(), pos.getY(), pos.getZ(),
                    SoundEvents.AMBIENT_CAVE, SoundSource.BLOCKS,
                    1.5f, 0.8f + player.getRandom().nextFloat() * 0.4f
            );
            level.explode(
                    null,
                    pos.getX(), pos.getY(), pos.getZ(),
                    1.2f, Level.ExplosionInteraction.BLOCK
            );
        }
    }
}
