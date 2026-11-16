package dev.tty7.mixintest.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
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

        if (itemStack.is(Items.MUSIC_DISC_LAVA_CHICKEN)) {
            for (int x = -1; x <= 1; ++x) {
                for (int z = -1; z <= 1; ++z) {
                    if (x == 0 && z == 0) continue;
                    BlockPos p = pos.offset(x, 0, z);
                    level.setBlock(p, Blocks.FIRE.defaultBlockState(), 3);

                    BlockPos above = p.above(3);
                    EntityType.CHICKEN.spawn((ServerLevel) level, above, EntitySpawnReason.BUCKET);
                }
            }
        }

        if (itemStack.is(Items.MUSIC_DISC_PIGSTEP)) {
            Direction dir = player.getDirection();
            BlockPos behind = pos.relative(dir);

            for (int i = 0; i < 3; ++i) {
                behind = behind.relative(dir).above();
                Pig pig = EntityType.PIG.spawn((ServerLevel) level, behind, EntitySpawnReason.BUCKET);
                if (pig != null) {
                    pig.setNoAi(true);
                }
                level.setBlock(behind, Blocks.PINK_STAINED_GLASS.defaultBlockState(), 3);
            }


        }
    }
}
