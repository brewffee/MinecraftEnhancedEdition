package dev.tty7.mixintest.mixin;

import dev.tty7.mixintest.access.Drank;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;

@Mixin(Consumable.class)
public abstract class ConsumableMixin {
    @Inject(method = "onConsume", at = @At("HEAD"))
    private void lactoseIntolderants(@NotNull Level level, LivingEntity user, @NotNull ItemStack stack, CallbackInfoReturnable<ItemStack> cir) {
        if (stack.is(Items.MILK_BUCKET)) {
            System.out.println("diddrank");

            Drank drinker = (Drank) user;
            drinker.mixintest$drankMilk(true);
        }
    }

    @Inject(method = "onConsume", at = @At("HEAD"))
    private void threeDayBlindingStew(@NotNull Level level, LivingEntity user, @NotNull ItemStack stack, CallbackInfoReturnable<ItemStack> cir) {
       final Set<Item> STEWS = Set.of( // didnt know this could crash mc
                Items.BEETROOT_SOUP,
                Items.SUSPICIOUS_STEW,
                Items.RABBIT_STEW,
                Items.MUSHROOM_STEW
        );

        if (STEWS.contains(stack.getItem())) {
            user.addEffect(new MobEffectInstance(MobEffects.HUNGER, 120, 4));
            user.addEffect(new MobEffectInstance(MobEffects.POISON, 180, 1));
            user.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 180, 2));
            user.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 240, 3));
            user.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 360, 2));
        }
    }
}
