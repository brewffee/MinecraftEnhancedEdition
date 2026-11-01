package dev.tty7.mixintest.util;

import net.minecraft.resources.Identifier;

public class Util {
    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("mixintest", path);
    }
}
