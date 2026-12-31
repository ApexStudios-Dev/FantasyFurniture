package dev.apexstudios.fantasyfurniture.venthyr;

import dev.apexstudios.fantasyfurniture.set.FurnitureSet;
import dev.apexstudios.fantasyfurniture.set.FurnitureTemplates;
import dev.apexstudios.registree.api.Registree;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(VenthyrFurnitureSet.ID)
public class VenthyrFurnitureSet {
    public static final String ID = "fantasyfurniture_venthyr";
    public static final Registree REGISTREE = Registree.create(ID);
    // TODO: add fancy table (new block or variant of existing table)
    public static final FurnitureSet FURNITURE_SET = FurnitureTemplates.WOODEN.bake(REGISTREE, "venthyr");

    public VenthyrFurnitureSet(IEventBus modBus) {
        REGISTREE.register(modBus);
    }
}
