package dev.tty7.minecraftenhancededition.mixin;

import dev.tty7.minecraftenhancededition.util.Util;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BooleanSupplier;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void mee$lightningScroll(BooleanSupplier haveTime, CallbackInfo ci) {
        ServerLevel level = (ServerLevel) (Object) this;
        if (!level.isThundering()) return;

        for (ServerPlayer player: level.players()) {
            if (!player.getItemBySlot(EquipmentSlot.HEAD).toString().contains("copper") && !Util.randomChance(level, 2500)) continue;
            EntityType.LIGHTNING_BOLT.spawn(level, player.blockPosition(), EntitySpawnReason.BUCKET);
        }
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void mee$alwaysThunder(BooleanSupplier haveTime, CallbackInfo ci) {
        ServerLevel level = (ServerLevel) (Object) this;

        if (level.isRaining() && !level.isThundering()) level.getWeatherData().setThundering(true);
    }

    @ModifyConstant(method = "tickThunder", constant = @Constant(intValue = 100000))
    private int mee$veryVeryFrightening(int constant) {
        return 6000;
    }
}
