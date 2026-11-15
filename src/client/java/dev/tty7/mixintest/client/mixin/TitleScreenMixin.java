package dev.tty7.mixintest.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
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
    private boolean mixintest$theNarratorIsHere = false;

    @Unique
    private RandomSource random = RandomSource.create();

    protected TitleScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void Please(CallbackInfo ci) {
        if (mixintest$theNarratorIsHere) return;
        mixintest$theNarratorIsHere = true;

        Minecraft mc = Minecraft.getInstance();
        if (random.nextInt(4) == 0) {
            mc.setScreen(new AccessibilityOnboardingScreen(mc.options, () -> mc.setScreen(this)));
        }
    }

    @Unique
    private Set<Component> buttonLabels = Set.of(
            Component.translatable("menu.singleplayer"),
            Component.translatable("menu.multiplayer"),
            Component.translatable("menu.online"),
            Component.translatable("menu.options"),
            Component.translatable("menu.quit")
    );

    @Inject(method = "init", at = @At("TAIL"))
    private void cardtrick(CallbackInfo ci) {
        Screen screen = (Screen) (Object) this;

        List<Button> buttons = new ArrayList<>();

        for (GuiEventListener child: screen.children()) {
            if (child instanceof Button button && buttonLabels.contains(button.getMessage())) {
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
