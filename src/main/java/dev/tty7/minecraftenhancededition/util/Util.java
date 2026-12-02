package dev.tty7.minecraftenhancededition.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.List;

import static dev.tty7.minecraftenhancededition.MinecraftEnhancedEdition.MOD_ID;

public class Util {
    public static final RandomSource random = RandomSource.create();

    @Contract("_ -> new")
    public static @NotNull Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static boolean isAlmostZero(double value) {
        return Math.abs(value) < 0.0001;
    }

    public static float randomFloat(@NotNull Entity entity) {
        return randomFloat(entity.getRandom());
    }

    public static float randomFloat(@NotNull Level level) {
        return randomFloat(level.getRandom());
    }

    public static float randomFloat(@NotNull RandomSource randomSource) {
        return randomSource.nextFloat();
    }

    public static double randomDouble(@NotNull Entity entity) {
        return randomDouble(entity.getRandom());
    }

    public static double randomDouble(@NotNull Level level) {
        return randomDouble(level.getRandom());
    }

    public static double randomDouble() {
        return randomDouble(random);
    }

    public static double randomDouble(@NotNull RandomSource randomSource) {
        return randomSource.nextDouble();
    }

    public static boolean randomBool(@NotNull Entity entity) {
        return randomBool(entity.getRandom());
    }

    public static boolean randomBool(@NotNull Level level) {
        return randomBool(level.getRandom());
    }

    public static boolean randomBool(@NotNull RandomSource randomSource) {
        return randomSource.nextBoolean();
    }

    public static long randomLong(@NotNull Entity entity) {
        return randomLong(entity.getRandom());
    }

    public static long randomLong(@NotNull Level level) {
        return randomLong(level.getRandom());
    }

    public static long randomLong(@NotNull RandomSource randomSource) {
        return randomSource.nextLong();
    }

    public static int randomInt(@NotNull Entity entity, int bound) {
        return randomInt(entity.getRandom(), bound);
    }

    public static int randomInt(@NotNull Level level, int bound) {
        return randomInt(level.getRandom(), bound);
    }

    public static int randomInt(@NotNull RandomSource randomSource, int bound) {
        return randomSource.nextInt(bound);
    }

    public static boolean randomChance(@NotNull Entity entity, int chance) {
        return randomChance(entity.getRandom(), chance);
    }

    public static boolean randomChance(@NotNull Level level, int chance) {
        return randomChance(level.getRandom(), chance);
    }

    public static boolean randomChance(@NotNull RandomSource randomSource, int chance) {
        return chance > 0 && randomSource.nextInt(chance) == 0;
    }

    public static float randomPitch(@NotNull Entity entity) {
        return randomPitch(entity.getRandom());
    }

    public static float randomPitch(@NotNull Level level) {
        return randomPitch(level.getRandom());
    }

    public static float randomPitch(@NotNull RandomSource randomSOurce) {
        return 0.8f + randomSOurce.nextFloat() * 0.4f;
    }

    public static <T> T randomEntry(@NotNull List<T> list, @NotNull Entity entity) {
        return randomEntry(list, entity.getRandom());
    }

    public static <T> T randomEntry(@NotNull List<T> list, @NotNull Level level) {
        return randomEntry(list, level.getRandom());
    }

    public static <T> T randomEntry(@NotNull List<T> list) {
        return randomEntry(list, random);
    }

    public static <T> T randomEntry(@NotNull List<T> list, @NotNull RandomSource randomSource) {
        return list.get(randomSource.nextInt(list.size()));
    }

    @Contract("_ -> new")
    public static @NotNull Vec3 pos(@NotNull Entity entity) {
        return new Vec3(entity.getX(), entity.getY(), entity.getZ());
    }

    public static void windCharge(@NotNull Entity source, @NotNull Vec3 pos) {
        windCharge(source, pos, 1.2f);
    }

    public static void windCharge(@NotNull Entity source, @NotNull Vec3 pos, float factor) {
        source.level().explode(
            source,
            null,
            AbstractWindCharge.EXPLOSION_DAMAGE_CALCULATOR,
            pos.x, pos.y, pos.z,
            factor,
            false,
            Level.ExplosionInteraction.TRIGGER,
            ParticleTypes.GUST_EMITTER_SMALL,
            ParticleTypes.GUST_EMITTER_LARGE,
            WeightedList.of(),
            SoundEvents.WIND_CHARGE_BURST
        );
    }

    public static void explode(@NotNull Level level, @NotNull BlockPos pos) {
        explode(level, pos, 1.2f);
    }

    public static void explode(@NotNull Level level, @NotNull BlockPos pos, float factor) {
        level.explode(null, pos.getX(), pos.getY(), pos.getZ(), factor, Level.ExplosionInteraction.BLOCK);
    }

    public static void explode(@NotNull Entity source) {
        explode(source, 1.2f);
    }

    public static void explode(@NotNull Entity source, float factor) {
        source.level().explode(
            source, source.getX(), source.getY(), source.getZ(), factor, Level.ExplosionInteraction.TNT
        );
    }

    public static void explode(@NotNull Level level, @NotNull Vec3 pos) {
        explode(level, pos, 1.2f);
    }

    public static void explode(@NotNull Level level, @NotNull Vec3 pos, float factor) {
        level.explode(null, pos.x, pos.y, pos.z, factor, Level.ExplosionInteraction.TNT);
    }

    public static void explode(@NotNull Level level, @NotNull Vec3 pos, float factor, boolean fire) {
        level.explode(null, pos.x, pos.y, pos.z, factor, fire, Level.ExplosionInteraction.TNT);
    }

    public static void playSound(Entity entity, SoundEvent event, SoundSource source) {
        playSound(entity, event, source, 1, 1);
    }

    public static void playSound(Entity entity, SoundEvent event, SoundSource source, float volume) {
        playSound(entity, event, source, volume, 1);
    }

    public static void playSound(@NotNull Entity entity, SoundEvent event, SoundSource source, float volume, float pitch) {
        entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(), event, source, volume, pitch);
    }

    public static void playSound(@NotNull Level level, BlockPos pos, @NotNull Holder<@NotNull SoundEvent> eventHolder, SoundSource source) {
        playSound(level, pos, eventHolder.value(), source, 1, 1);
    }

    public static void playSound(@NotNull Level level, BlockPos pos, @NotNull Holder<@NotNull SoundEvent> eventHolder, SoundSource source, float volume) {
        playSound(level, pos, eventHolder.value(), source, volume, 1);
    }

    public static void playSound(@NotNull Level level, BlockPos pos, @NotNull Holder<@NotNull SoundEvent> eventHolder, SoundSource source, float volume, float pitch) {
        playSound(level, pos, eventHolder.value(), source, volume, pitch);
    }

    public static void playSound(@NotNull Level level, Vec3 pos, SoundEvent event, SoundSource source) {
        playSound(level, pos, event, source, 1, 1);
    }

    public static void playSound(@NotNull Level level, Vec3 pos, SoundEvent event, SoundSource source, float volume) {
        playSound(level, pos, event, source, volume, 1);
    }

    public static void playSound(@NotNull Level level, @NotNull Vec3 pos, SoundEvent event, SoundSource source, float volume, float pitch) {
        level.playSound(null, pos.x, pos.y, pos.z, event, source, volume, pitch);
    }

    public static void playSound(@NotNull Level level, BlockPos pos, SoundEvent event, SoundSource source) {
        playSound(level, pos, event, source, 1, 1);
    }

    public static void playSound(@NotNull Level level, BlockPos pos, SoundEvent event, SoundSource source, float volume) {
        playSound(level, pos, event, source, volume, 1);
    }

    public static void playSound(@NotNull Level level, BlockPos pos, SoundEvent event, SoundSource source, float volume, float pitch) {
        level.playSound(null, pos, event, source, volume, pitch);
    }
}
