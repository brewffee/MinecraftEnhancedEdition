package dev.tty7.minecraftenhancededition.access;

import net.minecraft.world.level.BlockGetter;

public interface MultiPortal {
    enum PortalType {
        OBSIDIAN,
        GLOWSTONE,
        MIXED
    }

    PortalType mee$getType(BlockGetter level);
}
