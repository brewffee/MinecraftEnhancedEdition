package dev.tty7.minecraftenhancededition.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.MusicManager;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.Musics;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(MusicManager.class)
public abstract class MusicManagerMixin {
    @ModifyVariable(method = "tick", at = @At("STORE"), name = "music")
    private Music mee$wrongSide(Music music) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || music == null) return music;

        ResourceKey<@NotNull Level> dimension = mc.level.dimension();

        if (dimension == Level.OVERWORLD) return Musics.END;
        if (dimension == Level.NETHER) return Musics.CREATIVE;
        if (dimension == Level.END) return Musics.UNDER_WATER;

        return music;
    }
}
