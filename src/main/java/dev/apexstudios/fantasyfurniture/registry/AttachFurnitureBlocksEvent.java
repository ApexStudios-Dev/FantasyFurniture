package dev.apexstudios.fantasyfurniture.registry;

import java.util.function.Supplier;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;
import org.jetbrains.annotations.ApiStatus;

public final class AttachFurnitureBlocksEvent extends Event implements IModBusEvent {
    @ApiStatus.Internal
    AttachFurnitureBlocksEvent() {}

    @SafeVarargs
    public final void attachBlocks(FurnitureKey<?> key, Supplier<? extends Block>... blocks) {
        for(var block : blocks) {
            attachBlock(key, block);
        }
    }

    public void attachBlock(FurnitureKey<?> key, Supplier<? extends Block> block) {
        FurnitureBlockAttachments.attachBlock(key, block);
    }
}
