package dev.tty7.minecraftenhancededition.client.util;

import net.minecraft.util.RandomSource;

// prevents client from consuming global random (turns out that's really bad! whoops!!!)
public class ClientUtil {
    public static final RandomSource random = RandomSource.create();
}
