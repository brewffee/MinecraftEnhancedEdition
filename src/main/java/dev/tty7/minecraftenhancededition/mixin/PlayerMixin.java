package dev.tty7.minecraftenhancededition.mixin;

import dev.tty7.minecraftenhancededition.access.Drank;
import dev.tty7.minecraftenhancededition.access.FakeDrowning;
import dev.tty7.minecraftenhancededition.access.SuperMario;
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
    private boolean mee$definitelyIsFakingThatShit = false;

    @Override
    public boolean mee$isDefinitelyIsFakingThatShit() {
        return mee$definitelyIsFakingThatShit;
    }

    @Override
    public void mee$setDefinitelyIsFakingThatShit(boolean value) {
        this.mee$definitelyIsFakingThatShit = value;
    }

    @Unique
    private int mee$boing = 0;

    @Unique
    private int mee$tickSinceBoing = 1024;

    @Unique
    private boolean mee$mario = false;

    @Unique
    private boolean mee$wasAirborne = false;

    @Override
    public int mee$getBoings() {
        return mee$boing;
    }

    @Override
    public void mee$setBoings(int boings) {
        mee$boing = boings;
    }

    @Override
    public int mee$tickSinceBoing() {
        return mee$tickSinceBoing;
    }

    @Override
    public void mee$setTickSinceBoing(int ticks) {
        mee$tickSinceBoing = ticks;
    }

    @Override
    public boolean mee$letsAGo() {
        return mee$mario;
    }

    @Override
    public void mee$itsAMe(boolean mario) {
        mee$mario = mario;
    }

    @Override
    public boolean mee$wasAIrborne() {
        return mee$wasAirborne;
    }

    @Override
    public void mee$setAirborne(boolean state) {
        mee$wasAirborne = state;
    }

    @Unique
    private boolean mee$drankMilj = false;

    @Override
    public boolean mee$milj() {
        return mee$drankMilj;
    }

    @Override
    public void mee$drankMilk(boolean drank) {
        mee$drankMilj = drank;
    }

    @Inject(method = "getDestroySpeed", at = @At("RETURN"), cancellable = true)
    private void mee$tungItFast(BlockState state, CallbackInfoReturnable<Float> cir) {
        Player player = (Player) (Object) this;

        if (player.getMainHandItem().is(Items.WOODEN_HOE)) {
            cir.setReturnValue(cir.getReturnValue() * 16);
        }
    }

    @Inject(method = "hasCorrectToolForDrops", at = @At("HEAD"), cancellable = true)
    private void mee$andTungItReliably(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        Player player = (Player) (Object) this;

        if (player.getMainHandItem().is(Items.WOODEN_HOE)) {
            cir.setReturnValue(true);
        }
    }

    @ModifyVariable(method = "giveExperiencePoints", at = @At("HEAD"), argsOnly = true, name = "i")
    private int mee$theXpThatKillsYou(int i) {
        Player player = (Player) (Object) this;
        if (player instanceof ServerPlayer serverPlayer) {
            FakeDrowning fakeDrowning = (FakeDrowning) serverPlayer;
            fakeDrowning.mee$setDefinitelyIsFakingThatShit(true);

            try {
                serverPlayer.hurtServer(serverPlayer.level(), serverPlayer.damageSources().fall(), 1);
                serverPlayer.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 20, 4));
            } finally {
                fakeDrowning.mee$setDefinitelyIsFakingThatShit(false);
            }
        }

        return i * 20;
    }

    @Unique
    private void mee$playGold(float vol) {
        Player player = (Player) (Object) this;

        if (player.getItemBySlot(EquipmentSlot.FEET).is(Items.GOLDEN_BOOTS)) {
            player.level().playSound(
                null,
                player.getX(), player.getY(), player.getZ(),
                SoundEvents.BELL_BLOCK,
                SoundSource.BLOCKS,
                vol,
                0.8f + player.getRandom().nextFloat() * 0.4f
            );
        }
    }

    @Inject(method = "playStepSound", at = @At("HEAD"))
    private void mee$THETOUCHOFMIDAS(BlockPos onPos, BlockState onState, CallbackInfo ci) {
        mee$playGold(1);
    }

    @Inject(method = "causeFallDamage", at = @At("HEAD"))
    private void boomg(double fallDistance, float damageModifier, DamageSource damageSource, CallbackInfoReturnable<Boolean> cir) {
        mee$playGold(0.4f + (float) fallDistance);
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void mee$heLurks(CallbackInfo ci) {
        Player player = (Player) (Object) this;

        // milk
        if (mee$milj()) {
            player.addEffect(new MobEffectInstance(MobEffects.POISON, 180, 3));
            player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 100, 2));
            mee$drankMilk(false);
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
                    1,
                    0.8f + player.getRandom().nextFloat() * 0.4f
                );
            }
        }
    }
}
