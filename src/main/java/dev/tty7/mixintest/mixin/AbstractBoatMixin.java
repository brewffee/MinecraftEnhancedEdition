package dev.tty7.mixintest.mixin;

import dev.tty7.mixintest.access.DeadBoat;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractBoat.class)
public abstract class AbstractBoatMixin implements DeadBoat {
    @Unique
    private static final EntityDataAccessor<@NotNull Integer> mixintest$DEATHAGE = SynchedEntityData.defineId(AbstractBoat.class, EntityDataSerializers.INT);

    @Unique
    private int mixintest$invulntime = 0; //400 max

    @Unique
    private Item mixintest$boat;

    @Override
    public void mixintest$setBoat(Item item) {
        mixintest$boat = item;
    }

    @Override
    public Item mixintest$getBoat() {
        return mixintest$boat;
    }

    @Unique
    private Player mixintest$hurter;

    @Override
    public void mixintest$setHurter(Player hurter) {
        mixintest$hurter = hurter;
    }

    @Override
    public Player mixintest$getHurter() {
        return mixintest$hurter;
    }

    @Unique
    private boolean mixintest$willBDyin;

    @Override
    public void mixintest$setWillBDyin(boolean dyage) {
       mixintest$willBDyin = dyage;
    }

    @Override
    public boolean mixintest$willBDyin() {
        return mixintest$willBDyin;
    }

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void mixintest$defineDeathAge(@NotNull SynchedEntityData.Builder entityData, CallbackInfo ci) {
        entityData.define(mixintest$DEATHAGE, 0);
    }

    @Override
    public void mixintest$startDyin() {
        AbstractBoat boat = (AbstractBoat) (Object) this;
        SynchedEntityData data = boat.getEntityData();

        if (data.get(mixintest$DEATHAGE) != 0) return;
        data.set(mixintest$DEATHAGE, 1);

        boat.setInvulnerable(true);
    }

    @Override
    public float mixintest$getDeathProgress(float partialTicks) {
        AbstractBoat boat = (AbstractBoat) (Object) this;
        int age = boat.getEntityData().get(mixintest$DEATHAGE);
        if (age <= 0) return 0;
        return Math.min((age + partialTicks) / 200, 1);
    }

    @Inject(method = "remove", at = @At("HEAD"), cancellable = true)
    private void mixintest$death(Entity.RemovalReason reason, CallbackInfo ci) {
        AbstractBoat boat = (AbstractBoat) (Object) this;
        int age = boat.getEntityData().get(mixintest$DEATHAGE);
        if (age > 0) return;
        mixintest$startDyin();
        ci.cancel();
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void mixintest$performDeath(CallbackInfo ci) {
        AbstractBoat boat = (AbstractBoat) (Object) this;
        DeadBoat deadBoat = (DeadBoat) boat;
        SynchedEntityData data = boat.getEntityData();

        // save during boat death patch
        if (boat.isInvulnerable()) {
            mixintest$invulntime++;

            if (mixintest$invulntime >= 400) {
                boat.setInvulnerable(false);
                mixintest$invulntime = 0;
            }
        } else {
            mixintest$invulntime = 0;
        }

        int age = data.get(mixintest$DEATHAGE);
        if (age <= 0) return;

        if (!boat.level().isClientSide()) {
            if (age == 1) {
                // dragon 1028
                //boat.level().globalLevelEvent(1028, boat.blockPosition(), 0);
                boat.level().playSound(
                    null,
                    boat.blockPosition(),
                    SoundEvents.ENDER_DRAGON_DEATH,
                    SoundSource.BLOCKS,
                    0.25f, 1
                );

                if (deadBoat.mixintest$getHurter() instanceof ServerPlayer hurter) {
                    Component challengeName = Component.literal("[Free the Sea]")
                            .withStyle(
                                    Style.EMPTY.withColor(
                                            AdvancementType.CHALLENGE.getChatColor()
                                    ).withHoverEvent(
                                            new HoverEvent.ShowText(Component.literal("Good luck (of the sea)"))
                                    )
                            );

                    Component announcement = Component.translatable("chat.type.advancement.challenge", hurter.getDisplayName(), challengeName);

                    try {
                        boat.level().getServer().getPlayerList().broadcastSystemMessage(announcement, false);
                    } finally {
                        hurter.connection.send(new ClientboundSoundPacket(
                                Holder.direct(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE),
                                SoundSource.MASTER,
                                hurter.getX(),
                                hurter.getY(),
                                hurter.getZ(),
                                1.0F,
                                1.0F,
                                hurter.getRandom().nextLong()
                        ));
                    }
                }
            }

            if (age >= 200) {
                Item drop = deadBoat.mixintest$getBoat();

                if (drop != null) {
                    deadBoat.mixintest$setWillBDyin(true);
                    boat.destroy((ServerLevel) boat.level(), drop);
                } else {
                    boat.discard();
                }

                return;
            }

            data.set(mixintest$DEATHAGE, age + 1);
        }

        boat.setDeltaMovement(boat.getDeltaMovement().x, 0.1f, boat.getDeltaMovement().z);
        boat.setYRot(boat.getYRot() + 2);
        boat.setXRot(boat.getXRot() + 23);

        if (boat.level().isClientSide() && age >= 180) {
            double x = boat.getX() + (boat.getRandom().nextDouble() - 0.5) * 8;
            double y = boat.getY() + 2 + (boat.getRandom().nextDouble() - 0.5) * 4;
            double z = boat.getZ() + (boat.getRandom().nextDouble() - 0.5) * 8;

            boat.level().addParticle(
                    net.minecraft.core.particles.ParticleTypes.EXPLOSION,
                    x, y, z,
                    0, 0, 0
            );
        }
    }
}
