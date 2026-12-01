package dev.tty7.minecraftenhancededition.mixin;

import dev.tty7.minecraftenhancededition.access.Drank;
import dev.tty7.minecraftenhancededition.util.Groups;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static dev.tty7.minecraftenhancededition.MinecraftEnhancedEdition.LOGGER;

@Mixin(Consumable.class)
public abstract class ConsumableMixin {
    @Inject(method = "onConsume", at = @At("HEAD"))
    private void mee$lactoseIntolderants(@NotNull Level level, LivingEntity user, @NotNull ItemStack stack, CallbackInfoReturnable<ItemStack> cir) {
        if (stack.is(Items.MILK_BUCKET)) {
            LOGGER.debug("diddrank");

            Drank drinker = (Drank) user;
            drinker.mee$drankMilk(true);
        }
    }

    @Inject(method = "onConsume", at = @At("HEAD"))
    private void mee$threeDayBlindingStew(@NotNull Level level, LivingEntity user, @NotNull ItemStack stack, CallbackInfoReturnable<ItemStack> cir) {
        if (Groups.STEWS.contains(stack.getItem())) {
            user.addEffect(new MobEffectInstance(MobEffects.HUNGER, 120, 4));
            user.addEffect(new MobEffectInstance(MobEffects.POISON, 180, 1));
            user.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 180, 2));
            user.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 240, 3));
            user.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 360, 2));
        }
    }
}
