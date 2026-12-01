package dev.tty7.minecraftenhancededition.mixin;

import dev.tty7.minecraftenhancededition.access.DeadBoat;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.MinecraftServer;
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
    private static final EntityDataAccessor<@NotNull Integer> mee$DEATHAGE = SynchedEntityData.defineId(AbstractBoat.class, EntityDataSerializers.INT);

    @Unique
    private int mee$invulnTime = 0; //400 max

    @Unique
    private Item mee$boat;

    @Override
    public void mee$setBoat(Item item) {
        mee$boat = item;
    }

    @Override
    public Item mee$getBoat() {
        return mee$boat;
    }

    @Unique
    private Player mee$hurter;

    @Override
    public void mee$setHurter(Player hurter) {
        mee$hurter = hurter;
    }

    @Override
    public Player mee$getHurter() {
        return mee$hurter;
    }

    @Unique
    private boolean mee$willBDyin;

    @Override
    public void mee$setWillBDyin(boolean dyage) {
       mee$willBDyin = dyage;
    }

    @Override
    public boolean mee$willBDyin() {
        return mee$willBDyin;
    }

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void mee$defineDeathAge(@NotNull SynchedEntityData.Builder entityData, CallbackInfo ci) {
        entityData.define(mee$DEATHAGE, 0);
    }

    @Override
    public void mee$startDyin() {
        AbstractBoat boat = (AbstractBoat) (Object) this;
        SynchedEntityData data = boat.getEntityData();

        if (data.get(mee$DEATHAGE) != 0) return;
        data.set(mee$DEATHAGE, 1);

        boat.setInvulnerable(true);
    }

    @Override
    public float mee$getDeathProgress(float partialTicks) {
        AbstractBoat boat = (AbstractBoat) (Object) this;
        int age = boat.getEntityData().get(mee$DEATHAGE);
        if (age <= 0) return 0;
        return Math.min((age + partialTicks) / 200, 1);
    }

    @Inject(method = "remove", at = @At("HEAD"), cancellable = true)
    private void mee$death(Entity.RemovalReason reason, CallbackInfo ci) {
        AbstractBoat boat = (AbstractBoat) (Object) this;
        int age = boat.getEntityData().get(mee$DEATHAGE);
        if (age > 0) return;
        mee$startDyin();
        ci.cancel();
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void mee$performDeath(CallbackInfo ci) {
        AbstractBoat boat = (AbstractBoat) (Object) this;
        DeadBoat deadBoat = (DeadBoat) boat;
        SynchedEntityData data = boat.getEntityData();

        // save during boat death patch
        if (boat.isInvulnerable()) {
            mee$invulnTime++;

            if (mee$invulnTime >= 400) {
                boat.setInvulnerable(false);
                mee$invulnTime = 0;
            }
        } else {
            mee$invulnTime = 0;
        }

        int age = data.get(mee$DEATHAGE);
        if (age <= 0) return;

        if (!boat.level().isClientSide()) {
            if (age == 1) {
                boat.level().playSound(
                    null,
                    boat.blockPosition(),
                    SoundEvents.ENDER_DRAGON_DEATH,
                    SoundSource.BLOCKS,
                    0.25f, 1
                );

                if (deadBoat.mee$getHurter() instanceof ServerPlayer hurter) {
                    Component challengeName = Component.literal("[Free the Sea]")
                        .withStyle(
                            Style.EMPTY.withColor(AdvancementType.CHALLENGE.getChatColor())
                                .withHoverEvent(new HoverEvent.ShowText(Component.literal("Good luck (of the sea)")))
                        );

                    Component announcement = Component.translatable("chat.type.advancement.challenge", hurter.getDisplayName(), challengeName);

                    try {
                        MinecraftServer server = boat.level().getServer();
                        if (server != null) server.getPlayerList().broadcastSystemMessage(announcement, false);
                    } finally {
                        hurter.connection.send(new ClientboundSoundPacket(
                            Holder.direct(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE),
                            SoundSource.MASTER,
                            hurter.getX(), hurter.getY(), hurter.getZ(),
                            1, 1,
                            hurter.getRandom().nextLong()
                        ));
                    }
                }
            }

            if (age >= 200) {
                Item drop = deadBoat.mee$getBoat();

                if (drop != null) {
                    deadBoat.mee$setWillBDyin(true);
                    boat.destroy((ServerLevel) boat.level(), drop);
                } else {
                    boat.discard();
                }

                return;
            }

            data.set(mee$DEATHAGE, age + 1);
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
