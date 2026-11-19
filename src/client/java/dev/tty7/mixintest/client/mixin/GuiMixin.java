package dev.tty7.mixintest.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(Gui.class)
public abstract class GuiMixin {
    @Shadow @Final
    private static Identifier HOTBAR_OFFHAND_RIGHT_SPRITE;

    @ModifyExpressionValue(
        method = "extractItemHotbar",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/gui/Gui;HOTBAR_OFFHAND_LEFT_SPRITE:Lnet/minecraft/resources/Identifier;",
            opcode = Opcodes.GETSTATIC
        )
    )
    private Identifier mixintest$swapHands(Identifier original) {
        Minecraft mc = Minecraft.getInstance();
        return mc.options.mainHand().get() == HumanoidArm.RIGHT ? HOTBAR_OFFHAND_RIGHT_SPRITE : original;
    }

    @ModifyConstant(method = "extractItemHotbar", constant = @Constant(intValue = 91, ordinal = 3))
    private int mixintest$swapLSprite(int constant) {
        return -120;
    }

    @ModifyConstant(method = "extractItemHotbar", constant = @Constant(intValue = 91, ordinal = 4))
    private int mixintest$swapRSprite(int constant) {
        return -129;
    }

    @ModifyConstant(method = "extractItemHotbar", constant = @Constant(intValue = 91, ordinal = 5))
    private int mixintest$swapLItem(int constant) {
        return -127;
    }

    @ModifyConstant(method = "extractItemHotbar", constant = @Constant(intValue = 91, ordinal = 6))
    private int mixintest$swapRItem(int constant) {
        return -129;
    }
}
