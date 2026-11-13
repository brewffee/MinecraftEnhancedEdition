package dev.tty7.mixintest.util;

import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public class Util {
    @Contract("_ -> new")
    public static @NotNull Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("mixintest", path);
    }
}
