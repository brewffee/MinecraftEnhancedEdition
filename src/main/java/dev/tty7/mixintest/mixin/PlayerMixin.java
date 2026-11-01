package dev.tty7.mixintest.mixin;

import dev.tty7.mixintest.access.FakeDrowning;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;

import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerMixin implements FakeDrowning {
    @Unique
    private boolean mixintest$definitelyIsFakingThatShit = false;

    @Override
    public boolean mixintest$isDefinitelyIsFakingThatShit() {
        return mixintest$definitelyIsFakingThatShit;
    }

    @Override
    public void mixintest$setDefinitelyIsFakingThatShit(boolean value) {
        this.mixintest$definitelyIsFakingThatShit = value;
    }

    @Inject(method = "getDestroySpeed", at = @At("RETURN"), cancellable = true)
    private void tungItFast(BlockState state, CallbackInfoReturnable<Float> cir) {
        Player player = (Player) (Object) this;

        if (player.getMainHandItem().is(Items.WOODEN_HOE)) {
            cir.setReturnValue(cir.getReturnValue() * 16.0f);
        }
    }

    @Inject(method = "hasCorrectToolForDrops", at = @At("HEAD"), cancellable = true)
    private void andTungItReliably(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        Player player = (Player) (Object) this;

        if (player.getMainHandItem().is(Items.WOODEN_HOE)) {
            cir.setReturnValue(true);
        }
    }

    @ModifyVariable(method = "giveExperiencePoints", at = @At("HEAD"), argsOnly = true, name = "i")
    private int theXpThatKillsYou(int i) {
        System.out.println("modify xp");

        Player player = (Player) (Object) this;
        if (player instanceof ServerPlayer serverPlayer) {
            FakeDrowning fakeDrowning = (FakeDrowning) serverPlayer;
            fakeDrowning.mixintest$setDefinitelyIsFakingThatShit(true);

            try {
                serverPlayer.hurtServer(serverPlayer.level(), serverPlayer.damageSources().fall(), 1f);
                serverPlayer.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 20, 4));
            } finally {
                fakeDrowning.mixintest$setDefinitelyIsFakingThatShit(false);
            }
        }

        return i * 20;
    }

}
