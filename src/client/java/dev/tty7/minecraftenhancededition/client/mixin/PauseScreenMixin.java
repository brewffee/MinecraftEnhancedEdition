package dev.tty7.minecraftenhancededition.client.mixin;

import dev.tty7.minecraftenhancededition.util.Util;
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
    private boolean mee$theNarratorIsHere = false;

    @Unique
    private static boolean mee$bumpscosityEnabled = false;

    @Unique
    private static boolean mee$track1 = true;

    @Unique
    private Iterator<Map.Entry<Float, Integer>> mee$noteIterator;

    @Unique
    private int mee$noteDelay = 0;

    @Unique
    private static final List<Map.Entry<Float, Integer>> mee$notes = new ArrayList<>();

    @Unique
    private static float mee$step(int step) {
        return (float) Math.pow(2, (double) (step - 12) / 12);
    }

    static {
        mee$notes.add(Map.entry(mee$step(1), 4));
        mee$notes.add(Map.entry(mee$step(3), 6));
        mee$notes.add(Map.entry(mee$step(1), 8));
        mee$notes.add(Map.entry(mee$step(8), 10));
        mee$notes.add(Map.entry(mee$step(1), 4));
        mee$notes.add(Map.entry(mee$step(3), 6));
        mee$notes.add(Map.entry(mee$step(1), 8));
        mee$notes.add(Map.entry(mee$step(9), 0));
    }

    @Unique
    private static final List<Map.Entry<Float, Integer>> mee$notes2 = new ArrayList<>();

    static {
        mee$notes2.add(Map.entry(mee$step(3), 3));
        mee$notes2.add(Map.entry(mee$step(3), 3));
        mee$notes2.add(Map.entry(mee$step(10), 3));
        mee$notes2.add(Map.entry(mee$step(8), 0));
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
    private void mee$theBetterFeature(Screen screen, GridLayout.@NotNull RowHelper helper) {
        helper.addChild(
            Button.builder(
                Component.literal("Bumpscosity: " + (mee$bumpscosityEnabled ? "ON" : "OFF")),
                button -> {
                    mee$bumpscosityEnabled = !mee$bumpscosityEnabled;
                    button.setMessage(Component.literal("Bumpscosity: " + (mee$bumpscosityEnabled ? "ON" : "OFF")));
                }
            ).width(204).build(),
            2
        );
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void mee$Please(CallbackInfo ci) {
        if (mee$theNarratorIsHere) return;
        mee$theNarratorIsHere = true;

        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && Util.randomChance(mc.level, 4)) {
            mc.setScreen(new AccessibilityOnboardingScreen(mc.options, () -> mc.setScreen(this)));
        }
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void mee$incredible(CallbackInfo ci) {
        this.addRenderableWidget(
            Button.builder(
                Component.literal(mee$track1 ? "incredible secret" : "uncanny secret"),
                    button -> {
                        mee$noteIterator = mee$track1 ? mee$notes.iterator() : mee$notes2.iterator();
                        mee$noteDelay = 0;
                        mee$track1 = !mee$track1;
                        button.setMessage(Component.literal(mee$track1 ? "incredible secret" : "uncanny secret"));
                    }
            ).bounds(10, this.height - 30, 100, 20).build()
        );
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void mee$incrediblePerformance(CallbackInfo ci) {
        if (mee$noteIterator == null) return;

        if (mee$noteDelay > 0) {
            mee$noteDelay--;
            return;
        }

        if (!mee$noteIterator.hasNext()) {
            mee$noteIterator = null;
            return;
        }

        Map.Entry<Float, Integer> note = mee$noteIterator.next();

        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.player != null) {
            mc.level.playLocalSound(
                mc.player.getX(), mc.player.getY(), mc.player.getZ(),
                SoundEvents.NOTE_BLOCK_HARP.value(),
                SoundSource.RECORDS,
                1,
                note.getKey(),
                false
            );
        }

        mee$noteDelay = note.getValue();
    }

    @Shadow
    private Button disconnectButton;

    @Unique
    private static final Set<Component> mee$buttons = Set.of(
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
                if (mee$buttons.contains(button.getMessage()) || button == disconnectButton) {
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
