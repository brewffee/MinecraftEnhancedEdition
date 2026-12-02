package dev.tty7.minecraftenhancededition.client.mixin;

import dev.tty7.minecraftenhancededition.payload.SmartPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.EnderEyeItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EndPortalFrameBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnderEyeItem.class)
public abstract class EnderEyeItemMixin {
    @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
    private void mee$captchaStart(@NotNull UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        BlockState state = context.getLevel().getBlockState(context.getClickedPos());
        if (!state.is(Blocks.END_PORTAL_FRAME) || state.getValue(EndPortalFrameBlock.HAS_EYE) || context.getPlayer() == null) return;

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.screen instanceof ConfirmLinkScreen) {
            cir.setReturnValue(InteractionResult.FAIL);
            return;
        }

        if (context.getLevel().isClientSide()) {
            minecraft.setScreen(new ConfirmLinkScreen(smart -> {
                ClientPlayNetworking.send(new SmartPayload(context.getClickedPos(), smart));
                minecraft.setScreen(null);
            }, "penis penis penis", true));
        }

        cir.setReturnValue(InteractionResult.FAIL);
    }
}
