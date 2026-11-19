package dev.tty7.mixintest.access;

public interface SuperMario {
    int mixintest$getBoings();
    void mixintest$setBoings(int boings);

    int mixintest$tickSinceBoing();
    void mixintest$setTickSinceBoing(int ticks);

    boolean mixintest$letsAGo();
    void mixintest$itsAMe(boolean mario);

    boolean mixintest$wasAIrborne();
    void mixintest$setAirborne(boolean state);
}
