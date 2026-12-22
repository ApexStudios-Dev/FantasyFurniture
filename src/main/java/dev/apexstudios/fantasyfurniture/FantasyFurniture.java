package dev.apexstudios.fantasyfurniture;

import dev.apexstudios.fantasyfurniture.registry.FurnitureBlockAttachments;
import dev.apexstudios.fantasyfurniture.registry.FurnitureKeys;
import dev.apexstudios.fantasyfurniture.registry.FurnitureSet;
import net.minecraft.world.level.block.entity.BlockEntityTypeIds;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;

@Mod(FantasyFurniture.ID)
public final class FantasyFurniture {
    public static final String ID = "fantasyfurniture";

    public FantasyFurniture(IEventBus modBus) {
        modBus.addListener(EventPriority.HIGHEST, FMLCommonSetupEvent.class, event -> event.enqueueWork(() -> FurnitureBlockAttachments.post(modBus)));

        modBus.addListener(BlockEntityTypeAddBlocksEvent.class, event -> {
            event.modify(BlockEntityTypeIds.SIGN, FurnitureSet.collectAllBlocks(FurnitureKeys.SIGN));
            event.modify(BlockEntityTypeIds.HANGING_SIGN, FurnitureSet.collectAllBlocks(FurnitureKeys.HANGING_SIGN));
        });
    }
}
