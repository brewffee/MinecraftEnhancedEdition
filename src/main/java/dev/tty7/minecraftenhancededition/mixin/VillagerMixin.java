package dev.tty7.minecraftenhancededition.mixin;

import dev.tty7.minecraftenhancededition.util.Groups;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Villager.class)
public abstract class VillagerMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void mee$evilEvilGriefing(CallbackInfo ci) {
        Villager villager = (Villager) (Object) this;

        if (villager.getRandom().nextInt(62) == 0) {
            villager.setXRot(villager.getRandom().nextFloat() * 170 - 90);
        }

        if (villager.getRandom().nextInt(50) == 0) {
            HitResult hit = villager.pick(5, 0, false);
            if (hit.getType() == HitResult.Type.BLOCK) {
                BlockPos pos = ((BlockHitResult) hit).getBlockPos();
                BlockState state = villager.level().getBlockState(pos);

                if (!Groups.WORKSTATIONS.contains(state.getBlock()) && !state.is(BlockTags.BEDS) && state.getBlock().defaultDestroyTime() >= 0) {
                    villager.level().destroyBlock(pos, true, villager);
                }
            }
        }
    }
}
