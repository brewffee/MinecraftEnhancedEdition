package dev.tty7.mixintest.mixin;

import dev.tty7.mixintest.access.Drank;
import dev.tty7.mixintest.access.FakeDrowning;
import dev.tty7.mixintest.access.SuperMario;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerMixin implements FakeDrowning, SuperMario, Drank {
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

    @Unique
    private int mixintest$boing = 0;

    @Unique
    private int mixintest$tickSinceBoing = 1024;

    @Unique
    private boolean mixintest$mario = false;

    @Unique
    private boolean mixintest$wasAirborne = false;

    @Override
    public int mixintest$getBoings() {
        return mixintest$boing;
    }

    @Override
    public void mixintest$setBoings(int boings) {
        mixintest$boing = boings;
    }

    @Override
    public int mixintest$tickSinceBoing() {
        return mixintest$tickSinceBoing;
    }

    @Override
    public void mixintest$setTickSinceBoing(int ticks) {
        mixintest$tickSinceBoing = ticks;
    }

    @Override
    public boolean mixintest$letsAGo() {
        return mixintest$mario;
    }

    @Override
    public void mixintest$itsAMe(boolean mario) {
        mixintest$mario = mario;
    }

    @Override
    public boolean mixintest$wasAIrborne() {
        return mixintest$wasAirborne;
    }

    @Override
    public void mixintest$setAirborne(boolean state) {
        mixintest$wasAirborne = state;
    }

    @Unique
    private boolean mixintest$drankMilj = false;

    @Override
    public boolean mixintest$milj() {
        return mixintest$drankMilj;
    }

    @Override
    public void mixintest$drankMilk(boolean drank) {
        mixintest$drankMilj = drank;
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

    @Inject(method = "playStepSound", at = @At("HEAD"))
    private void THETOUCHOFMIDAS(BlockPos onPos, BlockState onState, CallbackInfo ci) {
        Player player = (Player) (Object) this;
        if (player.getItemBySlot(EquipmentSlot.FEET).is(Items.GOLDEN_BOOTS)) {
            player.level().playSound(
                    null,
                    player.getX(), player.getY(), player.getZ(),
                    SoundEvents.BELL_BLOCK,
                    SoundSource.BLOCKS,
                    1f,
                    0.8f + player.getRandom().nextFloat() * 0.4f
            );
        }
    }

    @Inject(method = "causeFallDamage", at = @At("HEAD"))
    private void boomg(double fallDistance, float damageModifier, DamageSource damageSource, CallbackInfoReturnable<Boolean> cir) {
        Player player = (Player) (Object) this;
        if (player.getItemBySlot(EquipmentSlot.FEET).is(Items.GOLDEN_BOOTS)) {
            player.level().playSound(
                    null,
                    player.getX(), player.getY(), player.getZ(),
                    SoundEvents.BELL_BLOCK,
                    SoundSource.BLOCKS,
                    0.4f + (float) player.fallDistance,
                    0.8f + player.getRandom().nextFloat() * 0.4f
            );
        }
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void heLurks(CallbackInfo ci) {
        Player player = (Player) (Object) this;

        // milk
        if (mixintest$milj()) {
            player.addEffect(new MobEffectInstance(MobEffects.POISON, 180, 3));
            player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 100, 2));
            mixintest$drankMilk(false);
        }

        if (!(player instanceof ServerPlayer serverPlayer)) return;

        if (player.onGround()) {
            BlockPos belowPos = player.blockPosition().below();
            BlockState below = player.level().getBlockState(belowPos);

            if (below.is(BlockTags.BASE_STONE_OVERWORLD) && player.getRandom().nextInt(160) == 0) {
                double x = player.getX() + player.getRandom().nextInt(9) - 4;
                double y = player.getY() + player.getRandom().nextInt(3) - 1;
                double z = player.getZ() + player.getRandom().nextInt(9) - 4;

                serverPlayer.level().playSound(
                        null,
                        x, y, z,
                        SoundEvents.SCULK_CLICKING,
                        SoundSource.BLOCKS,
                        1f,
                        0.8f + player.getRandom().nextFloat() * 0.4f
                );
            }//1/200
        }
    }
}
