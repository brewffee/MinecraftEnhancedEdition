package dev.tty7.mixintest.mixin;

import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.spider.CaveSpider;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Spider.class)
public abstract class SpiderMixin {
    @Inject(method = "finalizeSpawn", at = @At("TAIL"), cancellable = true)
    private void mixintest$spawnTheDemons(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason spawnReason, SpawnGroupData groupData, CallbackInfoReturnable<SpawnGroupData> cir) {
        Spider spider = (Spider) (Object) this;
        if (spider.getRandom().nextInt(5) == 0) {
            CaveSpider demon = EntityType.CAVE_SPIDER.create(spider.level(), EntitySpawnReason.BUCKET);
            if (demon == null) return;
            demon.setPos(spider.position());
            demon.setYRot(spider.getYRot());
            demon.setXRot(spider.getXRot());
            level.addFreshEntity(demon);
            spider.discard();
            cir.cancel();
        }
    }

    @Inject(method = "isClimbing", at = @At("HEAD"), cancellable = true)
    public void mixintest$isClimbing(@NotNull CallbackInfoReturnable<Boolean> cir) {
        Spider spider = (Spider) (Object) this;
        if (spider instanceof CaveSpider) return;
        cir.setReturnValue(false);
    }

    @Inject(method = "setClimbing", at = @At("HEAD"), cancellable = true)
    public void mixintest$noClimb(boolean value, @NotNull CallbackInfo ci) {
        Spider spider = (Spider) (Object) this;
        if (spider instanceof CaveSpider) return;
        ci.cancel();
    }

    @Inject(method = "createAttributes", at = @At("RETURN"))
    private static void mixintest$weew(@NotNull CallbackInfoReturnable<AttributeSupplier.Builder> cir) {
       cir.getReturnValue().add(Attributes.MOVEMENT_SPEED, 0.6F);
    }
}
