package dev.tty7.mixintest.client.mixin;

import dev.tty7.mixintest.payload.InventoryPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.resources.language.LanguageManager;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow
    public abstract LanguageManager getLanguageManager();

    @Unique
    private RandomSource random = RandomSource.create();

    @Inject(method = "<init>", at = @At("TAIL"))
    private void ahoy(CallbackInfo ci) {
        // todo:getLanguageManager().setSelected(random.nextBoolean() ? "en_pt" : "lol_us");
    }

    @Inject(method = "setScreen", at = @At("TAIL"))
    private void openInv(Screen screen, CallbackInfo ci) {
        if (screen instanceof InventoryScreen) {
            ClientPlayNetworking.send(new InventoryPayload());
        }
    }
}
