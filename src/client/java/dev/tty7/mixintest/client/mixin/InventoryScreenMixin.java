package dev.tty7.mixintest.client.mixin;

import dev.tty7.mixintest.util.Groups;
import dev.tty7.mixintest.util.Util;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin {
    @Unique
    private Mob mixintest$theImpostor;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void mixintest$whosThat(@NotNull Player player, CallbackInfo ci) {
        EntityType<?> type = Util.randomEntry(Groups.ALL_MOBS);
        Entity entity = type.create(player.level(), EntitySpawnReason.BUCKET);

        if (entity instanceof Mob mob) {
            for (EquipmentSlot slot: EquipmentSlot.values()) {
                ItemStack item = player.getItemBySlot(slot);

                if (mob.canUseSlot(slot) && !item.isEmpty()) {
                    mob.setItemSlot(slot, item.copy());
                }
            }

            mob.setNoAi(true);
            mixintest$theImpostor = mob;
        }
    }

    @ModifyArg(
        method = "extractBackground",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/inventory/InventoryScreen;extractEntityInInventoryFollowsMouse(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIIIIFFFLnet/minecraft/world/entity/LivingEntity;)V"
        ),
        index = 9
    )
    private LivingEntity mixintest$sussyVent(LivingEntity entity) {
        return mixintest$theImpostor != null ? mixintest$theImpostor : entity;
    }
}
