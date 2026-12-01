package dev.tty7.minecraftenhancededition.access;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

public interface DeadBoat {
    float mee$getDeathProgress(float partialTicks);

    void mee$setBoat(Item item);
    Item mee$getBoat();

    void mee$setHurter(Player hurter);
    Player mee$getHurter();

    void mee$startDyin();
    boolean mee$willBDyin();
    void mee$setWillBDyin(boolean dyage);
}
