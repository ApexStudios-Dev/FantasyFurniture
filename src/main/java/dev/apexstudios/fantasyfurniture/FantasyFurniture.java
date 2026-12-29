package dev.apexstudios.fantasyfurniture;

import dev.apexstudios.fantasyfurniture.data.FurnitureDataMaps;
import dev.apexstudios.registree.api.Registree;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(FantasyFurniture.ID)
public final class FantasyFurniture {
    public static final String ID = "fantasyfurniture";
    public static final Registree REGISTREE = Registree.create(ID);

    static {
        FurnitureRegistry.register();
        FurnitureDataMaps.register();
    }

    public FantasyFurniture(IEventBus modBus) {
        REGISTREE.register(modBus);
    }
}
