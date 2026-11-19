package dev.tty7.mixintest.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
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
    private void mixintest$lightningScroll(BooleanSupplier haveTime, CallbackInfo ci) {
        ServerLevel level = (ServerLevel) (Object) this;
        if (!level.isThundering()) return;

        for (ServerPlayer player: level.players()) {
            if (!player.getItemBySlot(EquipmentSlot.HEAD).toString().contains("copper") && level.getRandom().nextInt(2500) != 0) continue;

            LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(level, EntitySpawnReason.BUCKET);
            if (lightning != null) {
                lightning.moveOrInterpolateTo(player.getOnPos().getCenter());
                level.addFreshEntity(lightning);
            }
        }
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void mixintest$alwaysThunder(BooleanSupplier haveTime, CallbackInfo ci) {
        ServerLevel level = (ServerLevel) (Object) this;

        if (level.isRaining() && !level.isThundering()) level.getWeatherData().setThundering(true);
    }

    @ModifyConstant(method = "tickThunder", constant = @Constant(intValue = 100000))
    private int mixintest$veryVeryFrightening(int constant) {
        return 6000;
    }
}
