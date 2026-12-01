package dev.tty7.minecraftenhancededition.access;

public interface SuperMario {
    int mee$getBoings();
    void mee$setBoings(int boings);

    int mee$tickSinceBoing();
    void mee$setTickSinceBoing(int ticks);

    boolean mee$letsAGo();
    void mee$itsAMe(boolean mario);

    boolean mee$wasAIrborne();
    void mee$setAirborne(boolean state);
}
