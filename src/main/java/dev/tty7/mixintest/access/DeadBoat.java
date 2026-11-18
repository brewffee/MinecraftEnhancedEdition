package dev.tty7.mixintest.access;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

public interface DeadBoat {
    float mixintest$getDeathProgress(float partialTicks);

    void mixintest$setBoat(Item item);
    Item mixintest$getBoat();

    void mixintest$setHurter(Player hurter);
    Player mixintest$getHurter();

    void mixintest$startDyin();
    boolean mixintest$willBDyin();
    void mixintest$setWillBDyin(boolean dyage);




}
