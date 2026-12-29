package dev.apexstudios.fantasyfurniture.royal;

import dev.apexstudios.registree.api.Registree;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(RoyalFurnitureSet.ID)
public class RoyalFurnitureSet {
    public static final String ID = "fantasyfurniture_royal";
    public static final Registree REGISTREE = Registree.create(ID);

    public RoyalFurnitureSet(IEventBus modBus) {
        REGISTREE.register(modBus);
    }
}
