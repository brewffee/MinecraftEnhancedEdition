package dev.tty7.minecraftenhancededition.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.NoteBlock;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import static dev.tty7.minecraftenhancededition.MinecraftEnhancedEdition.LOGGER;

@Mixin(NoteBlock.class)
public abstract class NoteBlockMixin {
    @ModifyVariable(method = "triggerEvent", at = @At(value = "STORE"), name = "soundEvent")
    private @NotNull Holder<@NotNull SoundEvent> mee$nse(Holder<@NotNull SoundEvent> soundEvent, @Local(argsOnly = true, name = "level") @NotNull Level level) {
        Holder<@NotNull SoundEvent> randomSound;

        do {
            randomSound = BuiltInRegistries.SOUND_EVENT.getRandom(level.getRandom()).orElseThrow();

            Identifier key = BuiltInRegistries.SOUND_EVENT.getKey(randomSound.value());
            if (key == null) continue;

            String path = key.getPath();
            LOGGER.debug(path);
            if (!path.startsWith("music.") && !path.startsWith("music_disc.")) {
                return randomSound;
            }
        } while (true);
    }
}
