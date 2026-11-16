package dev.tty7.mixintest.client.mixin;

import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.ConfirmScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ConfirmScreen.class)
public interface ConfirmScreenAccess {
    @Accessor("layout")
    LinearLayout mixintest$getLayout();

    @Accessor("callback")
    BooleanConsumer mixintest$cb();
}
