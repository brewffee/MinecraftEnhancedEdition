package dev.tty7.minecraftenhancededition.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static net.minecraft.world.level.block.LiquidBlock.POSSIBLE_FLOW_DIRECTIONS;

@Mixin(LiquidBlock.class)
public abstract class LiquidBlockMixin {
    @Shadow @Final
    protected FlowingFluid fluid;

    @Inject(method = "shouldSpreadLiquid", at = @At("HEAD"), cancellable = true)
    private void mee$thatMakesSense(Level level, BlockPos pos, BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (!this.fluid.defaultFluidState().is(FluidTags.LAVA)) return;

        boolean isOverSoulSoil = level.getBlockState(pos.below()).is(Blocks.SOUL_SOIL);

        for (Direction direction: POSSIBLE_FLOW_DIRECTIONS) {
            BlockPos neighbourPos = pos.relative(direction.getOpposite());
            if (level.getFluidState(neighbourPos).is(FluidTags.WATER)) {
                Block convertToBlock = level.getFluidState(pos).isSource() ? Blocks.COBBLESTONE : Blocks.OBSIDIAN;
                level.setBlockAndUpdate(pos, convertToBlock.defaultBlockState());

                cir.setReturnValue(false);
                return;
            }

            if (isOverSoulSoil && level.getBlockState(neighbourPos).is(Blocks.BLUE_ICE)) {
                level.setBlockAndUpdate(pos, Blocks.BASALT.defaultBlockState());

                cir.setReturnValue(false);
                return;
            }
        }
    }
}
