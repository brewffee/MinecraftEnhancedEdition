package dev.tty7.mixintest.access;

import net.minecraft.world.level.BlockGetter;

public interface MultiPortal {
    enum PortalType {
        OBSIDIAN,
        GLOWSTONE,
        MIXED
    }

    PortalType mixintest$getType(BlockGetter level);
}
