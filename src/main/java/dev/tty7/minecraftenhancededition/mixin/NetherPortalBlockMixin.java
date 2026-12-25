package dev.tty7.minecraftenhancededition.mixin;

import dev.tty7.minecraftenhancededition.access.MultiPortal;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.PortalShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NetherPortalBlock.class)
public abstract class NetherPortalBlockMixin {
    @Inject(method = "entityInside", at = @At("HEAD"))
    private void mee$portal(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier, boolean isPrecise, CallbackInfo ci) {
        for (Direction.Axis axis: new Direction.Axis[]{ Direction.Axis.X, Direction.Axis.Z }) {
            PortalShape fd = PortalShape.findAnyShape(level, pos, axis);
            MultiPortal portal = (MultiPortal) fd;
            if (fd.isValid() && portal.mee$getType(level) == MultiPortal.PortalType.GLOWSTONE) {
                entity.teleportTo(entity.getX(), 320, entity.getZ());
                break;
            }
        }
    }

    @ModifyVariable(method = "getPortalDestination", at = @At(value = "STORE"), name = "teleportationScale")
    private double mee$whereTheFuckAreWe(double teleportationScale) {
        return teleportationScale > 1 ? teleportationScale * 10 : teleportationScale / 10;
    }
}
