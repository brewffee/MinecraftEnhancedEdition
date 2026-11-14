package dev.tty7.mixintest.client.mixin;

import com.mojang.text2speech.Narrator;
import net.minecraft.client.GameNarrator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GameNarrator.class)
public interface RealNarrator {
    @Accessor("narrator")
    Narrator mixintest$getNarrator();
}