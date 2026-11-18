package dev.tty7.mixintest.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(ServerPlayerGameMode.class)
public abstract class ServerPlayerGameModeMixin {
    @Shadow
    protected ServerLevel level;

    @Shadow
    public abstract boolean destroyBlock(BlockPos pos);

    @Shadow
    public abstract InteractionResult useItemOn(ServerPlayer player, Level level, ItemStack itemStack, InteractionHand hand, BlockHitResult hitResult);

    @Unique
    private boolean mixintest$slipping;

    @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
    private void mixintest$misplace(ServerPlayer player, Level level, ItemStack itemStack, InteractionHand hand, BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir) {
        if (mixintest$slipping || level.getRandom().nextInt(32) != 0) return;
        mixintest$slipping = true;

        List<BlockPos> others = new ArrayList<>();

        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {
                    if (x == 0 && y == 0 && z == 0) continue;

                    BlockPos next = hitResult.getBlockPos().offset(x, y, z);
                    if (level.getBlockState(next).isAir()) others.add(next);
                }
            }
        }
        if (!others.isEmpty()) {
            BlockPos newPos = others.get(level.getRandom().nextInt(others.size()));
            BlockHitResult newHit = new BlockHitResult(new Vec3(newPos), hitResult.getDirection(), newPos, false);

            useItemOn(player, level, itemStack, hand, newHit);
        }
        mixintest$slipping = false;

        cir.setReturnValue(InteractionResult.FAIL);
    }


    @Inject(method = "destroyBlock", at = @At("HEAD"), cancellable = true)
    private void mixintest$slipped(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (mixintest$slipping || level.getRandom().nextInt(32) != 0) return;
        mixintest$slipping = true;

        List<BlockPos> others = new ArrayList<>();

        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {
                    if (x == 0 && y == 0 && z == 0) continue;

                    BlockPos next = pos.offset(x, y, z);
                    if (!level.getBlockState(next).isAir()) others.add(next);
                }
            }
        }

        if (!others.isEmpty()) destroyBlock(others.get(level.getRandom().nextInt(others.size())));

        mixintest$slipping = false;

        cir.setReturnValue(true);
    }
}