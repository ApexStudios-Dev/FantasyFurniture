package dev.apexstudios.fantasyfurniture;

import dev.apexstudios.fantasyfurniture.data.FurnitureDataMaps;
import dev.apexstudios.fantasyfurniture.set.FurnitureEntry;
import dev.apexstudios.fantasyfurniture.set.FurnitureSet;
import dev.apexstudios.registree.api.Registree;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;

@Mod(FantasyFurniture.ID)
public final class FantasyFurniture {
    public static final String ID = "fantasyfurniture";
    public static final Registree REGISTREE = Registree.create(ID);

    static {
        FurnitureRegistry.register();
        FurnitureDataMaps.register();
    }

    public FantasyFurniture(IEventBus modBus) {
        modBus.addListener(BlockEntityTypeAddBlocksEvent.class, event -> {
            for(var set : FurnitureSet.allSets()) {
                for(var entry : set.entries().values()) {
                    if(entry instanceof FurnitureEntry.Sign sign) {
                        event.modify(BlockEntityTypes.SIGN, sign.standingBlock().value(), sign.wallBlock().value());
                    } else if(entry instanceof FurnitureEntry.HangingSign hangingSign) {
                        event.modify(BlockEntityTypes.HANGING_SIGN, hangingSign.ceilingBlock().value(), hangingSign.wallBlock().value());
                    }
                }
            }
        });

        REGISTREE.register(modBus);
    }
}
