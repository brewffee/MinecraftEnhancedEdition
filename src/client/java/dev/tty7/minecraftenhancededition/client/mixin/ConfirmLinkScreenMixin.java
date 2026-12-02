package dev.tty7.minecraftenhancededition.client.mixin;

import dev.tty7.minecraftenhancededition.client.util.ClientUtil;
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

import static dev.tty7.minecraftenhancededition.MinecraftEnhancedEdition.LOGGER;

@Mixin(ConfirmLinkScreen.class)
public abstract class ConfirmLinkScreenMixin {
    @Unique
    private static boolean mee$lookingForPenis = false;

    @Unique
    private @Nullable EditBox mee$answerEdit;

    @Unique
    private static String mee$problem;

    @Unique
    private static int mee$answer;

    @Unique
    private static void mee$genProblem() {
        boolean multip = ClientUtil.random.nextBoolean();

        if (multip) {
            int num1 = ClientUtil.random.nextInt(13);
            int num2 = ClientUtil.random.nextInt(13);
            mee$answer = num1 * num2;
            mee$problem = num1 + " * " + num2;
        } else {
            int num1 = ClientUtil.random.nextInt(33);
            int num2 = ClientUtil.random.nextInt(33);

            boolean addition = ClientUtil.random.nextBoolean();
            mee$answer = addition ? num1 + num2 : num1 - num2;
            mee$problem = num1 + (addition ? " + " : " - ") + num2;
        }

        // extra a/s op
        if (ClientUtil.random.nextBoolean()) {
            int num = ClientUtil.random.nextInt(33);

            boolean addition = ClientUtil.random.nextBoolean();
            mee$answer += (addition ? num : -num);
            mee$problem += (addition ? " + " : " - ") + num;
        }

        LOGGER.debug("gennd prob {} = {}", mee$problem, mee$answer);
    }

    @ModifyVariable(
        method = "<init>(Lit/unimi/dsi/fastutil/booleans/BooleanConsumer;Ljava/lang/String;Z)V",
        at = @At("HEAD"), argsOnly = true, name = "url"
    )
    private static @NotNull String mee$showProblem(String url) {
        mee$lookingForPenis = Objects.equals(url, "penis penis penis");
        mee$genProblem();
        return mee$problem;
    }

    @Inject(method = "confirmMessage(Z)Lnet/minecraft/network/chat/MutableComponent;", at = @At("HEAD"), cancellable = true)
    private static void mee$setConfirm(boolean trusted, CallbackInfoReturnable<MutableComponent> cir) {
        if (!mee$lookingForPenis) return;
        cir.setReturnValue(Component.literal("Just to prove you are a player, please answer the following math challenge:"));
    }

    @Inject(method = "addAdditionalText", at = @At("HEAD"), cancellable = true)
    private void mee$hideAddText(@NotNull CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "addButtons", at = @At("HEAD"), cancellable = true)
    private void mee$addButtons(LinearLayout buttonLayout, CallbackInfo ci) {
        if (!mee$lookingForPenis) return;
        mee$lookingForPenis = false;

        ConfirmScreenAccess cs = (ConfirmScreenAccess) this;
        ScreenAccess screen = (ScreenAccess) this;

        mee$answerEdit = buttonLayout.addChild(
            new EditBox(screen.mee$getFont(), screen.mee$getWidth() / 2 - 75, 160, 48, 20, Component.literal("Answer"))
        );

        buttonLayout.addChild(Button.builder(Component.translatable("gui.ok"), _ -> {
            String value = mee$answerEdit.getValue();
            int given = Integer.MAX_VALUE;

            try {
                given = Integer.parseInt(value);
            } catch (Exception _) { }

            cs.mee$cb().accept(!value.isEmpty() && given == mee$answer);
        }).width(32).build());

        ci.cancel();
    }
}
