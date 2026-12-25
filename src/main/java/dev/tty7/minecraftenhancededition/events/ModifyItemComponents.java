package dev.tty7.minecraftenhancededition.events;

import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BedItem;
import org.jetbrains.annotations.NotNull;

public class ModifyItemComponents {
    public static void register() {
        DefaultItemComponentEvents.MODIFY.register(ModifyItemComponents::execute);
    }

    private static void execute(DefaultItemComponentEvents.@NotNull ModifyContext modifyContext) {
        modifyContext.modify(
            item -> item instanceof BedItem, ((builder, _) -> builder.set(DataComponents.MAX_STACK_SIZE, 2))
        );
    }
}

