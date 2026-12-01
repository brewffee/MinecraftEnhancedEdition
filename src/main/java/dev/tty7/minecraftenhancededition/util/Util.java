package dev.tty7.minecraftenhancededition.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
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

    public static <T> T randomEntry(@NotNull List<T> list) {
        return randomEntry(list, random);
    }

    public static <T> T randomEntry(@NotNull List<T> list, RandomSource randomSource) {
        return list.get(randomSource.nextInt(list.size()));
    }

    public static void windCharge(@NotNull Entity source, @NotNull Vec3 pos) {
        windCharge(source, pos, 1.2f);
    }

    public static void windCharge(@NotNull Entity source, @NotNull Vec3 pos, float factor) {
        source.level().explode(
            source,
            null,
            AbstractWindCharge.EXPLOSION_DAMAGE_CALCULATOR,
            pos.x(), pos.y(), pos.z(),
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
}
