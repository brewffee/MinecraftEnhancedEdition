package dev.tty7.mixintest.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.*;

@Mixin(PauseScreen.class)
public abstract class PauseScreenMixin extends Screen {
    @Unique
    private boolean mixintest$theNarratorIsHere = false;

    @Unique
    private static boolean mixintest$bumpscosityEnabled = false;

    @Unique
    private static boolean mixintest$track1 = true;

    @Unique
    private Iterator<Map.Entry<Float, Integer>> mixintest$noteIterator;

    @Unique
    private int mixintest$noteDelay = 0;

    @Unique
    private static final List<Map.Entry<Float, Integer>> mixintest$notes = new ArrayList<>();

    @Unique
    private static float mixintest$step(int step) {
        return (float) Math.pow(2, (double) (step - 12) / 12);
    }

    static {
        mixintest$notes.add(Map.entry(mixintest$step(1), 4));
        mixintest$notes.add(Map.entry(mixintest$step(3), 6));
        mixintest$notes.add(Map.entry(mixintest$step(1), 8));
        mixintest$notes.add(Map.entry(mixintest$step(8), 10));
        mixintest$notes.add(Map.entry(mixintest$step(1), 4));
        mixintest$notes.add(Map.entry(mixintest$step(3), 6));
        mixintest$notes.add(Map.entry(mixintest$step(1), 8));
        mixintest$notes.add(Map.entry(mixintest$step(9), 0));
    }

    @Unique
    private static final List<Map.Entry<Float, Integer>> mixintest$notes2 = new ArrayList<>();

    static {
        mixintest$notes2.add(Map.entry(mixintest$step(3), 3));
        mixintest$notes2.add(Map.entry(mixintest$step(3), 3));
        mixintest$notes2.add(Map.entry(mixintest$step(10), 3));
        mixintest$notes2.add(Map.entry(mixintest$step(8), 0));
    }

    protected PauseScreenMixin(Component title) {
        super(title);
    }

    @Redirect(
        method = "createPauseMenu",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/PauseScreen;addFeedbackButtons(Lnet/minecraft/client/gui/screens/Screen;Lnet/minecraft/client/gui/layouts/GridLayout$RowHelper;)V"
        )
    )
    private void mixintest$theBetterFeature(Screen screen, GridLayout.@NotNull RowHelper helper) {
        helper.addChild(
            Button.builder(
                Component.literal("Bumpscosity: " + (mixintest$bumpscosityEnabled ? "ON" : "OFF")),
                button -> {
                    mixintest$bumpscosityEnabled = !mixintest$bumpscosityEnabled;
                    button.setMessage(Component.literal("Bumpscosity: " + (mixintest$bumpscosityEnabled ? "ON" : "OFF")));
                }
            ).width(204).build(),
            2
        );
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void mixintest$Please(CallbackInfo ci) {
        if (mixintest$theNarratorIsHere) return;
        mixintest$theNarratorIsHere = true;

        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.getRandom().nextInt(4) == 0) {
            mc.setScreen(new AccessibilityOnboardingScreen(mc.options, () -> mc.setScreen(this)));
        }
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void mixintest$incredible(CallbackInfo ci) {
        this.addRenderableWidget(
            Button.builder(
                Component.literal(mixintest$track1 ? "incredible secret" : "uncanny secret"),
                    button -> {
                        mixintest$noteIterator = mixintest$track1 ? mixintest$notes.iterator() : mixintest$notes2.iterator();
                        mixintest$noteDelay = 0;
                        mixintest$track1 = !mixintest$track1;
                        button.setMessage(Component.literal(mixintest$track1 ? "incredible secret" : "uncanny secret"));
                    }
            ).bounds(10, this.height - 30, 100, 20).build()
        );
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void mixintest$incrediblePerformance(CallbackInfo ci) {
        if (mixintest$noteIterator == null) return;

        if (mixintest$noteDelay > 0) {
            mixintest$noteDelay--;
            return;
        }

        if (!mixintest$noteIterator.hasNext()) {
            mixintest$noteIterator = null;
            return;
        }

        Map.Entry<Float, Integer> note = mixintest$noteIterator.next();

        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.player != null) {
            mc.level.playLocalSound(
                mc.player.getX(), mc.player.getY(), mc.player.getZ(),
                SoundEvents.NOTE_BLOCK_HARP.value(),
                SoundSource.RECORDS,
                1.0F,
                note.getKey(),
                false
            );
        }

        mixintest$noteDelay = note.getValue();
    }

    @Shadow
    private Button disconnectButton;

    @Unique
    private static final Set<Component> mixintest$buttons = Set.of(
            Component.translatable("menu.returnToGame"),
            Component.translatable("gui.advancements"),
            Component.translatable("gui.stats"),
            Component.translatable("menu.options"),
            Component.translatable("menu.shareToLan")
    );

    @Inject(method = "init", at = @At("TAIL"))
    private void shuffleButtons(CallbackInfo ci) {
        List<Button> selected = new ArrayList<>();
        for (GuiEventListener child: this.children()) {
            if (child instanceof Button button) {
                if (mixintest$buttons.contains(button.getMessage()) || button == disconnectButton) {
                    selected.add(button);
                }
            }
        }

        if (selected.size() < 2) return;

        List<int[]> positions = new ArrayList<>();
        for (Button button: selected) {
            positions.add(new int[]{
                    button.getX(),
                    button.getY(),
                    button.getWidth()
            });
        }

        Collections.shuffle(selected);
        for (int i = 0; i < selected.size(); i++) {
            Button button = selected.get(i);
            int[] pos = positions.get(i);

            button.setWidth(pos[2]);
            button.setPosition(pos[0], pos[1]);
        }
    }
}
