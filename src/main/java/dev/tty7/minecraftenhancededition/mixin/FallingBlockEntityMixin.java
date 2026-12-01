package dev.tty7.minecraftenhancededition.mixin;

import dev.tty7.minecraftenhancededition.util.Util;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FallingBlockEntity.class)
public abstract class FallingBlockEntityMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void mee$toTheSkies(CallbackInfo ci) {
        FallingBlockEntity fbe = (FallingBlockEntity) (Object) this;
        Level level = fbe.level();

        if (fbe.getY() >= 240) {
            if (!level.isClientSide()) {
                Util.explode(fbe, 4);

                ItemStack stack = new ItemStack(fbe.getBlockState().getBlock().asItem());
                if (!stack.isEmpty()) {
                    ItemEntity item = new ItemEntity(level, fbe.getX(), fbe.getY(), fbe.getZ(), stack);
                    level.addFreshEntity(item);
                }
            }

            fbe.discard();
            return;
        }

        Vec3 velocity = fbe.getDeltaMovement();
        fbe.setDeltaMovement(
            velocity.x,
            Math.max(0, velocity.y + 0.04) + 0.04,
            velocity.z
        );
    }
}
