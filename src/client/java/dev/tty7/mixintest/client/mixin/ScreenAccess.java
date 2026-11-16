package dev.tty7.mixintest.client.mixin;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Screen.class)
public interface ScreenAccess {
    @Accessor("font")
    Font mixintest$getFont();

    @Accessor("width")
    int mixintest$getWidth();
}
