package dev.tty7.minecraftenhancededition.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.FlintAndSteelItem;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(FlintAndSteelItem.class)
public abstract class FlintAndSteelItemMixin {
    @ModifyVariable(method = "useOn", at = @At("STORE"), name = "pos")
    private @NotNull BlockPos mee$liarLiar(BlockPos pos, @Local(name = "player") @NotNull Player player) {
        return player.getOnPos();
    }
}
