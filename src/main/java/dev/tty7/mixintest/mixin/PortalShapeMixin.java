package dev.tty7.mixintest.mixin;

import dev.tty7.mixintest.access.MultiPortal;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.PortalShape;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PortalShape.class)
public abstract class PortalShapeMixin implements MultiPortal {
    @Shadow
    @Final
    private int height;

    @Shadow
    @Final
    private int width;

    @Shadow
    @Final
    private BlockPos bottomLeft;

    @Shadow
    @Final
    private Direction rightDir;

    @Redirect(
            method = { "getDistanceUntilEdgeAboveFrame", "getDistanceUntilTop", "hasTopFrame" },
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockBehaviour$StatePredicate;test(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Z")
    ) private static boolean multiPortal(@NotNull BlockBehaviour.StatePredicate p, BlockState state, BlockGetter level, BlockPos pos) {
        return p.test(state, level, pos) || state.is(Blocks.GLOWSTONE);
    }

    @Override
    public PortalType mixintest$getType(BlockGetter level) {
        int obi = 0, glo = 0;

        for (int x = 0; x < width; ++x) {
            BlockPos bottom = bottomLeft.relative(rightDir, x).below();
            BlockPos top = bottomLeft.relative(rightDir, x).above(height);

            if (level.getBlockState(bottom).is(Blocks.OBSIDIAN)) obi++;
            if (level.getBlockState(bottom).is(Blocks.GLOWSTONE)) glo++;

            if (level.getBlockState(top).is(Blocks.OBSIDIAN)) obi++;
            if (level.getBlockState(top).is(Blocks.GLOWSTONE)) glo++;
        }

        for (int y = 0; y < height; y++) {
            BlockPos left = bottomLeft.relative(Direction.UP, y).relative(rightDir.getOpposite());
            BlockPos right = bottomLeft.relative(Direction.UP, y).relative(rightDir, width);

            if (level.getBlockState(left).is(Blocks.OBSIDIAN)) obi++;
            if (level.getBlockState(left).is(Blocks.GLOWSTONE)) glo++;

            if (level.getBlockState(right).is(Blocks.OBSIDIAN)) obi++;
            if (level.getBlockState(right).is(Blocks.GLOWSTONE)) glo++;
        }

        if (obi > 0 && glo == 0) return PortalType.OBSIDIAN;
        if (obi == 0 && glo > 0) return PortalType.GLOWSTONE;
        return PortalType.MIXED;
    }

    @Inject(method = "createPortalBlocks", at = @At("HEAD"), cancellable = true)
    private void makePortal(@NotNull LevelAccessor level, CallbackInfo ci) {
        if (level.isClientSide()) return;
        PortalType type = ((MultiPortal) (Object) this).mixintest$getType(level);
        ServerLevel serverLevel = (ServerLevel) level;
        if (type == PortalType.OBSIDIAN) return;

        if (type == PortalType.MIXED) {
            serverLevel.explode(
                null,
                bottomLeft.getX() + 0.5,
                bottomLeft.getY() + 0.5,
                bottomLeft.getZ() + 0.5,
                8,
                Level.ExplosionInteraction.BLOCK
            );

            ci.cancel();
            return;
        }

        if (type == PortalType.GLOWSTONE) {
            BlockState portalState = Blocks.END_PORTAL.defaultBlockState();
            BlockPos.betweenClosed(this.bottomLeft, this.bottomLeft.relative(Direction.UP, this.height - 1).relative(this.rightDir, this.width - 1))
                    .forEach(pos -> level.setBlock(pos, portalState, 18));

            ci.cancel();
        }
    }
}
