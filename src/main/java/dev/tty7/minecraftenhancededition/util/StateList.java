package dev.tty7.minecraftenhancededition.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class StateList {
    private final Level level;
    private Map<BlockPos, BlockState> blocks;

    public StateList(@NotNull Level level) {
        this.level = level;
        this.blocks = new HashMap<>();
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public boolean isEmpty() {
        return blocks.isEmpty();
    }

    public List<BlockPos> getPositions() {
        return blocks.keySet().stream().toList();
    }

    public List<BlockState> getStates() {
        return blocks.values().stream().toList();
    }

    public @NotNull Map.Entry<BlockPos, BlockState> getRandom() {
        List<Map.Entry<BlockPos, BlockState>> entries = new ArrayList<>(blocks.entrySet());
        return entries.get(level.getRandom().nextInt(entries.size()));
    }

    public @NotNull BlockPos getRandomPos() {
        return getRandom().getKey();
    }

    public @NotNull BlockState getRandomState() {
        return getRandom().getValue();
    }

    @Contract(mutates = "this")
    private void addBlock(BlockPos pos) {
        blocks.put(pos, level.getBlockState(pos));
    }
    
    @Contract(mutates = "this")
    public @NotNull StateList findXNeighbors(BlockPos origin) {
        for (int y = -1; y <= 1; y++) {
            for (int z = -1; z <= 1; z++) {
                if (y == 0 && z == 0) continue;

                addBlock(origin.offset(0, y, z));
            }
        }

        return this;
    }

    @Contract(mutates = "this")
    public @NotNull StateList findYNeighbors(BlockPos origin) {
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                if (x == 0 && z == 0) continue;

                addBlock(origin.offset(x, 0, z));
            }
        }

        return this;
    }

    @Contract(mutates = "this")
    public @NotNull StateList findZNeighbors(BlockPos origin) {
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                if (x == 0 && y == 0) continue;

                addBlock(origin.offset(x, y, 0));
            }
        }

        return this;
    }

    @Contract(mutates = "this")
    public @NotNull StateList findAdjacent(@NotNull BlockPos origin) {
        addBlock(origin.above());
        addBlock(origin.below());

        addBlock(origin.north());
        addBlock(origin.south());
        addBlock(origin.east());
        addBlock(origin.west());

        return this;
    }

    @Contract(mutates = "this")
    public @NotNull StateList findAllNeighbors(BlockPos origin) {
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {
                    if (x == 0 && y == 0 && z == 0) continue;

                    addBlock(origin.offset(x, y, z));
                }
            }
        }

        return this;
    }

    public @NotNull StateList filterAir() {
        return this.filterAir(false);
    }

    public @NotNull StateList filterAir(boolean inverse) {
        StateList list = new StateList(this.level);
        list.blocks = blocks.entrySet().stream().filter(entry -> inverse != entry.getValue().isAir())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        return list;
    }

    public @NotNull StateList filterGrounded() {
        return this.filterGrounded(false);
    }

    public @NotNull StateList filterGrounded(boolean inverse) {
        StateList list = new StateList(level);

        list.blocks = blocks.entrySet().stream().filter(entry -> inverse == level.getBlockState(entry.getKey().below()).isAir())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        return list;
    }
}
