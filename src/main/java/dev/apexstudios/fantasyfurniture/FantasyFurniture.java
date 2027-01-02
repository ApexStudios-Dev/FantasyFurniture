package dev.apexstudios.fantasyfurniture;

import dev.apexstudios.fantasyfurniture.data.FurnitureModelData;
import dev.apexstudios.registree.api.Registree;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(FantasyFurniture.ID)
public final class FantasyFurniture {
    public static final String ID = "fantasyfurniture";
    public static final Registree REGISTREE = Registree.create(ID);

    public FantasyFurniture(IEventBus modBus) {
        FurnitureRegistry.register();
        FurnitureModelData.register();

        REGISTREE.register(modBus);
    }
}
