package dev.tty7.mixintest.mixin;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public abstract class ItemMixin {
    @Inject(method = "getUseDuration", at = @At("RETURN"), cancellable = true)
    private void bigBite(@NotNull ItemStack itemStack, LivingEntity user, CallbackInfoReturnable<Integer> cir) {
        FoodProperties food = itemStack.get(DataComponents.FOOD);
        if (food != null) {
            int biggerBitesTakeThiiiisLong = Math.round(food.saturation() * 4);
            cir.setReturnValue(cir.getReturnValue() + biggerBitesTakeThiiiisLong);
        }
    }
}
