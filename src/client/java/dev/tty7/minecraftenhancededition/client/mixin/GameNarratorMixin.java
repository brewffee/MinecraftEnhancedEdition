package dev.tty7.minecraftenhancededition.client.mixin;

import dev.tty7.minecraftenhancededition.payload.JBLPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static dev.tty7.minecraftenhancededition.MinecraftEnhancedEdition.LOGGER;

@Mixin(GameNarrator.class)
public abstract class GameNarratorMixin {
    @Inject(method = "narrateMessage", at = @At("HEAD"))
    private void jblSpeakers(String message, boolean interrupt, CallbackInfo ci) {
        LOGGER.debug("narrated: {}", message);

        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.level != null && ClientPlayNetworking.canSend(JBLPayload.TYPE)) {
            ClientPlayNetworking.send(new JBLPayload(message, interrupt, mc.player.getUUID()));
        }
    }
}
