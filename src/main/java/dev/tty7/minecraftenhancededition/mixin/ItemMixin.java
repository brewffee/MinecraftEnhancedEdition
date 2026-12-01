package dev.tty7.minecraftenhancededition.mixin;

import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public abstract class ItemMixin {
    @Unique
    private static Item mee$getVegivalent(@NotNull Item meat) {
        if (meat.equals(Items.RABBIT_STEW))     return Items.PUMPKIN_PIE;
        if (meat.equals(Items.COOKED_PORKCHOP)) return Items.PUMPKIN_PIE;
        if (meat.equals(Items.COOKED_BEEF))     return Items.PUMPKIN_PIE;
        if (meat.equals(Items.COOKED_CHICKEN))  return Items.GOLDEN_CARROT;
        if (meat.equals(Items.COOKED_MUTTON))   return Items.GOLDEN_CARROT;
        if (meat.equals(Items.COOKED_SALMON))   return Items.GOLDEN_CARROT;
        if (meat.equals(Items.COOKED_COD))      return Items.BREAD;
        if (meat.equals(Items.COOKED_RABBIT))   return Items.BREAD;
        if (meat.equals(Items.ROTTEN_FLESH))    return Items.POISONOUS_POTATO;
        if (meat.equals(Items.BEEF))            return Items.CARROT;
        if (meat.equals(Items.PORKCHOP))        return Items.CARROT;
        if (meat.equals(Items.RABBIT))          return Items.CARROT;
        if (meat.equals(Items.CHICKEN))         return Items.POISONOUS_POTATO;
        if (meat.equals(Items.COD))             return Items.MELON_SLICE;
        if (meat.equals(Items.MUTTON))          return Items.MELON_SLICE;
        if (meat.equals(Items.SALMON))          return Items.GLOW_BERRIES;
        if (meat.equals(Items.SPIDER_EYE))      return Items.SWEET_BERRIES;
        if (meat.equals(Items.PUFFERFISH))      return Items.BEETROOT;
        if (meat.equals(Items.TROPICAL_FISH))   return Items.DRIED_KELP;

        return Items.BOLT_ARMOR_TRIM_SMITHING_TEMPLATE;
    }

    @Inject(method = "getUseDuration", at = @At("RETURN"), cancellable = true)
    private void mee$bigVeganBite(@NotNull ItemStack itemStack, LivingEntity user, CallbackInfoReturnable<Integer> cir) {
        if (itemStack.is(ItemTags.MEAT) && user instanceof Player player && player.getFoodData().needsFood()) {
            Item veggoie = mee$getVegivalent(itemStack.getItem());
            if (veggoie != Items.BOLT_ARMOR_TRIM_SMITHING_TEMPLATE) {
                for (InteractionHand hand: InteractionHand.values()) {
                    if (user.getItemInHand(hand) == itemStack) {
                        user.setItemInHand(hand, new ItemStack(veggoie, itemStack.getCount()));
                        return;
                    }
                }
            }
        }

        FoodProperties food = itemStack.get(DataComponents.FOOD);
        if (food != null) {
            int biggerBitesTakeThiiiisLong = Math.round(food.saturation() * 4);
            cir.setReturnValue(cir.getReturnValue() + biggerBitesTakeThiiiisLong);
        }
    }
}
