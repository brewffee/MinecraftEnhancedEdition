package dev.tty7.minecraftenhancededition.client.mixin;

import dev.tty7.minecraftenhancededition.client.util.ClientUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {
    @Unique
    private boolean mee$theNarratorIsHere = false;

    protected TitleScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void mee$Please(CallbackInfo ci) {
        if (mee$theNarratorIsHere) return;
        mee$theNarratorIsHere = true;

        Minecraft mc = Minecraft.getInstance();
        if (ClientUtil.random.nextInt(4) == 0) {
            mc.setScreen(new AccessibilityOnboardingScreen(mc.options, () -> mc.setScreen(this)));
        }
    }

    @Unique
    private final Set<Component> mee$buttonLabels = Set.of(
            Component.translatable("menu.singleplayer"),
            Component.translatable("menu.multiplayer"),
            Component.translatable("menu.online"),
            Component.translatable("menu.options"),
            Component.translatable("menu.quit")
    );

    @Inject(method = "init", at = @At("TAIL"))
    private void mee$cardTrick(CallbackInfo ci) {
        List<Button> buttons = new ArrayList<>();

        for (GuiEventListener child: this.children()) {
            if (child instanceof Button button && mee$buttonLabels.contains(button.getMessage())) {
                buttons.add(button);
            }
        }

        if (buttons.size() != 5) return;

        List<int[]> positions = new ArrayList<>();
        for (Button button: buttons) {
            positions.add(new int[]{
                    button.getX(), button.getY(),
                    button.getWidth()
            });
        }

        Collections.shuffle(buttons);
        for (int i = 0; i < buttons.size(); i++) {
            Button button = buttons.get(i);
            int[] pos = positions.get(i);

            button.setWidth(pos[2]);
            button.setPosition(pos[0], pos[1]);
        }
    }
}
