package dev.tty7.mixintest.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;

@Mixin(Villager.class)
public abstract class VillagerMixin {
    @Unique
    private static final Set<Block> WORKSTATIONS = Set.of(
            Blocks.STONECUTTER, Blocks.LOOM, Blocks.CARTOGRAPHY_TABLE, Blocks.FURNACE, Blocks.BLAST_FURNACE,
            Blocks.SMOKER, Blocks.SMITHING_TABLE, Blocks.GRINDSTONE, Blocks.FLETCHING_TABLE, Blocks.BARREL,
            Blocks.LECTERN, Blocks.COMPOSTER, Blocks.CAULDRON, Blocks.BREWING_STAND
    );

    @Inject(method = "tick", at = @At("TAIL"))
    private void evilEvilGriefing(CallbackInfo ci) {
        Villager villager = (Villager) (Object) this;

        if (villager.getRandom().nextInt(62) == 0) {
            villager.setXRot(villager.getRandom().nextFloat() * 170 - 90);
        }

        if (villager.getRandom().nextInt(50) == 0) {
            HitResult hit = villager.pick(5, 0, false);
            if (hit.getType() == HitResult.Type.BLOCK) {
                BlockPos pos = ((BlockHitResult) hit).getBlockPos();
                BlockState state = villager.level().getBlockState(pos);

                if (!WORKSTATIONS.contains(state.getBlock()) && !state.is(BlockTags.BEDS) && state.getBlock().defaultDestroyTime() >= 0) {
                    villager.level().destroyBlock(pos, true, villager);
                }
            }
        }
    }
}
