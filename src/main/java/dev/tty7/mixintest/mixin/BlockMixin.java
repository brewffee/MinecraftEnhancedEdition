package dev.tty7.mixintest.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(Block.class)
public abstract class BlockMixin {
    @Unique
    private static final ThreadLocal<Boolean> mixintest$vanillaCall = ThreadLocal.withInitial(() -> false);

    @Unique
    private static ItemStack mixintest$getLogType(Block block) {
        if (block == Blocks.OAK_LEAVES)         return new ItemStack(Items.OAK_LOG);
        if (block == Blocks.SPRUCE_LEAVES)      return new ItemStack(Items.SPRUCE_LOG);
        if (block == Blocks.BIRCH_LEAVES)       return new ItemStack(Items.BIRCH_LOG);
        if (block == Blocks.JUNGLE_LEAVES)      return new ItemStack(Items.JUNGLE_LOG);
        if (block == Blocks.ACACIA_LEAVES)      return new ItemStack(Items.ACACIA_LOG);
        if (block == Blocks.DARK_OAK_LEAVES)    return new ItemStack(Items.DARK_OAK_LOG);
        if (block == Blocks.MANGROVE_LEAVES)    return new ItemStack(Items.MANGROVE_LOG);
        if (block == Blocks.CHERRY_LEAVES)      return new ItemStack(Items.CHERRY_LOG);
        if (block == Blocks.PALE_OAK_LEAVES)    return new ItemStack(Items.PALE_OAK_LOG);
        if (block == Blocks.WARPED_WART_BLOCK)  return new ItemStack(Items.WARPED_STEM);
        if (block == Blocks.NETHER_WART_BLOCK)  return new ItemStack(Items.CRIMSON_STEM);

        return ItemStack.EMPTY;
    }

    @Unique
    private static Block mixintest$getLeafeType(Block block) {
        if (block == Blocks.OAK_LOG)        return Blocks.OAK_LEAVES;
        if (block == Blocks.SPRUCE_LOG)     return Blocks.SPRUCE_LEAVES;
        if (block == Blocks.BIRCH_LOG)      return Blocks.BIRCH_LEAVES;
        if (block == Blocks.JUNGLE_LOG)     return Blocks.JUNGLE_LEAVES;
        if (block == Blocks.ACACIA_LOG)     return Blocks.ACACIA_LEAVES;
        if (block == Blocks.DARK_OAK_LOG)   return Blocks.DARK_OAK_LEAVES;
        if (block == Blocks.MANGROVE_LOG)   return Blocks.MANGROVE_LEAVES;
        if (block == Blocks.CHERRY_LOG)     return Blocks.CHERRY_LEAVES;
        if (block == Blocks.PALE_OAK_LOG)   return Blocks.PALE_OAK_LEAVES;
        if (block == Blocks.WARPED_STEM)    return Blocks.WARPED_WART_BLOCK;
        if (block == Blocks.CRIMSON_STEM)   return Blocks.NETHER_WART_BLOCK;

        return Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS;
    }


    @Inject(method = "getDrops(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemInstance;)Ljava/util/List;", at = @At("RETURN"), cancellable = true)
    private static void mixintest$sureMan(BlockState state, ServerLevel level, BlockPos pos, @Nullable BlockEntity blockEntity, @Nullable Entity breaker, ItemInstance tool, CallbackInfoReturnable<List<ItemStack>> cir) {
        if (mixintest$vanillaCall.get()) return;
        Block block = state.getBlock();

        if (state.is(BlockTags.LEAVES) || state.is(BlockTags.WART_BLOCKS)) {
            ItemStack log = mixintest$getLogType(block);

            if (!log.isEmpty()) {
                cir.setReturnValue(List.of(log));
            }
        } else if (state.is(BlockTags.LOGS)) {
            Block leaves = mixintest$getLeafeType(block);

            if (leaves != Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS) {
                mixintest$vanillaCall.set(true);
                try {
                    cir.setReturnValue(Block.getDrops(leaves.defaultBlockState(), level, pos, blockEntity, breaker, tool));
                } finally {
                    mixintest$vanillaCall.set(false);
                }
            }
        }
    }
}
