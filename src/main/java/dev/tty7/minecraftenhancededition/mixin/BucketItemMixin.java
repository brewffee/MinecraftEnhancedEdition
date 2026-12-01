package dev.tty7.minecraftenhancededition.mixin;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BucketItem.class)
public abstract class BucketItemMixin {
    @Mutable
    @Shadow
    @Final
    private Fluid content;

    @Inject(method = "use", at = @At("HEAD"))
    private void mee$theWatersWarmTrustMe(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        BucketItem bucket = (BucketItem) (Object) this;
        if (bucket.equals(Items.AXOLOTL_BUCKET)) {
            this.content = Fluids.LAVA;
        }
    }
}
