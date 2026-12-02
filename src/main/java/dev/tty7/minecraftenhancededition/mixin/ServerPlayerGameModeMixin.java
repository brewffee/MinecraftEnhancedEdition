package dev.tty7.minecraftenhancededition.mixin;

import dev.tty7.minecraftenhancededition.util.StateList;
import dev.tty7.minecraftenhancededition.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayerGameMode.class)
public abstract class ServerPlayerGameModeMixin {
    @Shadow
    protected ServerLevel level;

    @Shadow
    public abstract boolean destroyBlock(BlockPos pos);

    @Shadow
    @SuppressWarnings("UnusedReturnValue")
    public abstract InteractionResult useItemOn(ServerPlayer player, Level level, ItemStack itemStack, InteractionHand hand, BlockHitResult hitResult);

    @Unique
    private boolean mee$slipping;

    @Unique
    private boolean mee$lovely;


    @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
    private void mee$misplace(ServerPlayer player, Level level, ItemStack itemStack, InteractionHand hand, BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir) {
        if (mee$slipping || itemStack.is(ItemTags.BEDS) || !Util.randomChance(level, 32)) return;
        mee$slipping = true;

        StateList others = new StateList(level).findAllNeighbors(hitResult.getBlockPos()).filterAir();

        try {
            if (!others.isEmpty()) {
                BlockPos newPos = others.getRandomPos();
                BlockHitResult newHit = new BlockHitResult(new Vec3(newPos), hitResult.getDirection(), newPos, false);

                useItemOn(player, level, itemStack, hand, newHit);
            }
        } finally {
            mee$slipping = false;
        }

        cir.setReturnValue(InteractionResult.FAIL);
    }

    @Inject(method = "destroyBlock", at = @At("HEAD"), cancellable = true)
    private void mee$slipped(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (mee$slipping || !Util.randomChance(level, 32)) return;
        mee$slipping = true;

        StateList others = new StateList(level).findAllNeighbors(pos).filterAir(true);

        try {
            if (!others.isEmpty()) destroyBlock(others.getRandomPos());
        } finally {
            mee$slipping = false;
        }

        cir.setReturnValue(true);
    }

    @Inject(method = "useItemOn", at = @At("RETURN"), cancellable = true)
    private void mee$loveWins(ServerPlayer player, Level level, ItemStack itemStack, InteractionHand hand, BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir) {
        if (mee$lovely || level.isClientSide()) return;
        if (!cir.getReturnValue().consumesAction() || !itemStack.is(ItemTags.BEDS)) return;

        BlockPos placed = hitResult.getBlockPos().relative(hitResult.getDirection());
        BlockState placeState = level.getBlockState(placed);

        if (!(placeState.getBlock() instanceof BedBlock)) return;

        BlockPos originalFoot = placeState.getValue(BedBlock.PART) == BedPart.HEAD ? placed.relative(placeState.getValue(BedBlock.FACING).getOpposite()) : placed;
        BlockPos originalHead = originalFoot.relative(placeState.getValue(BedBlock.FACING));

        for (BlockPos pos : BlockPos.betweenClosed(placed.offset(-12, -4, -12), placed.offset(12, 4, 12))) {
            BlockState state = level.getBlockState(pos);

            if (!(state.getBlock() instanceof BedBlock)) continue;
            if (pos.equals(originalFoot) || pos.equals(originalHead)) continue;
            if (state.getValue(BedBlock.PART) != BedPart.FOOT) continue;

            mee$lovely = true;
            try {
                Direction facing = state.getValue(BedBlock.FACING);

                for (Direction dir: new Direction[]{ facing.getClockWise(), facing.getCounterClockWise()}) {
                    BlockPos foot = pos.relative(dir);
                    BlockPos head = foot.relative(facing);

                    if (!level.getBlockState(foot).isAir() || !level.getBlockState(head).isAir()) continue;

                    BlockState footState = placeState.setValue(BedBlock.FACING, facing).setValue(BedBlock.PART, BedPart.FOOT).setValue(BedBlock.OCCUPIED, false);
                    BlockState headState = footState.setValue(BedBlock.PART, BedPart.HEAD);

                    int flags = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;
                    level.setBlock(originalFoot, Blocks.AIR.defaultBlockState(), flags);
                    level.setBlock(originalHead, Blocks.AIR.defaultBlockState(), flags);

                    level.setBlock(foot, footState, Block.UPDATE_ALL);
                    level.setBlock(head, headState, Block.UPDATE_ALL);
                    ((ServerLevel) level).sendParticles(
                        ParticleTypes.HEART,
                        foot.getX() + 0.5,
                        foot.getY() + 1,
                        foot.getZ() + 0.5,
                        10,
                        0.3, 0.3, 0.3,
                        0
                    );

                    cir.setReturnValue(InteractionResult.SUCCESS);
                    return;
                }
            } finally {
                mee$lovely = false;
            }
        }
    }
}
