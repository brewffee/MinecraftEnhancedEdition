package dev.tty7.mixintest.client.mixin;

import dev.tty7.mixintest.util.Util;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Objects;

@Mixin(ConfirmLinkScreen.class)
public abstract class ConfirmLinkScreenMixin {
    @Unique
    private static boolean mixintest$lookingForPenis = false;

    @Unique
    private @Nullable EditBox mixintest$answerEdit;

    @Unique
    private static String mixintest$problem;

    @Unique
    private static int mixintest$answer;

    @Unique
    private static void mixintest$genProblem() {
        boolean multip = Util.random.nextBoolean();

        if (multip) {
            int num1 = Util.random.nextInt(13);
            int num2 = Util.random.nextInt(13);
            mixintest$answer = num1 * num2;
            mixintest$problem = num1 + " * " + num2;
        } else {
            int num1 = Util.random.nextInt(33);
            int num2 = Util.random.nextInt(33);

            boolean addition = Util.random.nextBoolean();
            mixintest$answer = addition ? num1 + num2 : num1 - num2;
            mixintest$problem = num1 + (addition ? " + " : " - ") + num2;
        }

        // extra a/s op
        if (Util.random.nextBoolean()) {
            int num = Util.random.nextInt(33);

            boolean addition = Util.random.nextBoolean();
            mixintest$answer += (addition ? num : -num);
            mixintest$problem += (addition ? " + " : " - ") + num;
        }

        System.out.println("gennd prob " + mixintest$problem + " = " + mixintest$answer);
    }

    @ModifyVariable(
        method = "<init>(Lit/unimi/dsi/fastutil/booleans/BooleanConsumer;Ljava/lang/String;Z)V",
        at = @At("HEAD"), argsOnly = true, name = "url"
    )
    private static @NotNull String mixintest$showProblem(String url) {
        mixintest$lookingForPenis = Objects.equals(url, "penis penis penis");
        mixintest$genProblem();
        return mixintest$problem;
    }

    @Inject(method = "confirmMessage(Z)Lnet/minecraft/network/chat/MutableComponent;", at = @At("HEAD"), cancellable = true)
    private static void mixintest$setConfirm(boolean trusted, CallbackInfoReturnable<MutableComponent> cir) {
        if (!mixintest$lookingForPenis) return;
        cir.setReturnValue(Component.literal("Just to prove you are a player, please answer the following math challenge:"));
    }

    @Inject(method = "addAdditionalText", at = @At("HEAD"), cancellable = true)
    private void mixintest$hideAddText(@NotNull CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "addButtons", at = @At("HEAD"), cancellable = true)
    private void mixintest$addButtons(LinearLayout buttonLayout, CallbackInfo ci) {
        if (!mixintest$lookingForPenis) return;
        mixintest$lookingForPenis = false;

        ConfirmScreenAccess cs = (ConfirmScreenAccess) this;
        ScreenAccess screen = (ScreenAccess) this;

        mixintest$answerEdit = buttonLayout.addChild(
            new EditBox(screen.mixintest$getFont(), screen.mixintest$getWidth() / 2 - 75, 160, 48, 20, Component.literal("Answer"))
        );

        buttonLayout.addChild(Button.builder(Component.translatable("gui.ok"), _ -> {
            String value = mixintest$answerEdit.getValue();
            int given = Integer.MAX_VALUE;

            try {
                given = Integer.parseInt(value);
            } catch (Exception _) {}

            cs.mixintest$cb().accept(!value.isEmpty() && given == mixintest$answer);
        }).width(32).build());

        ci.cancel();
    }
}
