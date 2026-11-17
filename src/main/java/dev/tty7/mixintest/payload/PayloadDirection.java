package dev.tty7.mixintest.payload;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public enum PayloadDirection {
    CLIENT(1),
    SERVER(2),
    BOTH(3);

    public final int mask;

    PayloadDirection(int mask) {
        this.mask = mask;
    }

    @Contract(pure = true)
    public boolean has(@NotNull PayloadDirection direction) {
        return (mask & direction.mask) != 0;
    }
}
