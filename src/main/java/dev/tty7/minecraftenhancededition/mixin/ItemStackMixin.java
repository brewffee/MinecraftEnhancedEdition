package dev.tty7.minecraftenhancededition.mixin;

import dev.tty7.minecraftenhancededition.util.Groups;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Inject(method = "processDurabilityChange", at = @At("HEAD"), cancellable = true)
    private void mee$tungTungLives(int amount, ServerLevel level, ServerPlayer player, CallbackInfoReturnable<Integer> cir) {
        ItemStack stack = (ItemStack) (Object) this;

        if (stack.is(Items.WOODEN_HOE) && level.getRandom().nextInt(5) != 0) {
            cir.setReturnValue(0);
        }

        if (Groups.MIDAS.contains(stack.getItem())) {
            level.playSound(
                null,
                player.getX(), player.getY(), player.getZ(),
                SoundEvents.BELL_BLOCK,
                SoundSource.PLAYERS,
                1.2f, level.getRandom().nextFloat() * 0.4f + 0.8f
            );
        }
    }
}
