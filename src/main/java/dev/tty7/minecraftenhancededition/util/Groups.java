package dev.tty7.minecraftenhancededition.util;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Set;

public class Groups {
    public static final List<EntityType<?>> ALL_ENTITIES = BuiltInRegistries.ENTITY_TYPE.stream().toList();

    public static final List<Item> ALL_ITEMS = BuiltInRegistries.ITEM.stream().toList();

    public static final List<EntityType<?>> ALL_MOBS = BuiltInRegistries.ENTITY_TYPE.stream()
        .filter(t -> t.getCategory() != MobCategory.MISC)
        .toList();

    public static final Set<Item> STEWS = Set.of(
        Items.BEETROOT_SOUP,
        Items.SUSPICIOUS_STEW,
        Items.RABBIT_STEW,
        Items.MUSHROOM_STEW
    );

    public static final Set<Block> WORKSTATIONS = Set.of(
        Blocks.STONECUTTER, Blocks.LOOM, Blocks.CARTOGRAPHY_TABLE, Blocks.FURNACE, Blocks.BLAST_FURNACE,
        Blocks.SMOKER, Blocks.SMITHING_TABLE, Blocks.GRINDSTONE, Blocks.FLETCHING_TABLE, Blocks.BARREL,
        Blocks.LECTERN, Blocks.COMPOSTER, Blocks.CAULDRON, Blocks.BREWING_STAND
    );

    public static final Set<Item> MIDAS = Set.of(
        Items.GOLDEN_SWORD, Items.GOLDEN_PICKAXE, Items.GOLDEN_AXE,
        Items.GOLDEN_SHOVEL, Items.GOLDEN_HOE, Items.GOLDEN_SPEAR
    );

    public static final Set<EntityType<?>> FOR_BIDEN = Set.of(
        EntityType.WITHER, EntityType.ENDER_DRAGON, EntityType.WARDEN
    );

    public static final Set<Block> SNOW_BLOCKS = Set.of(
        Blocks.SNOW,
        Blocks.SNOW_BLOCK,
        Blocks.POWDER_SNOW,
        Blocks.ICE,
        Blocks.BLUE_ICE,
        Blocks.FROSTED_ICE,
        Blocks.PACKED_ICE
    );
}
