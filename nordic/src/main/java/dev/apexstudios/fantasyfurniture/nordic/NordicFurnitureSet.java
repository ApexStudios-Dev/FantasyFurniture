package dev.apexstudios.fantasyfurniture.nordic;

import dev.apexstudios.fantasyfurniture.set.FurnitureSet;
import dev.apexstudios.fantasyfurniture.set.FurnitureTemplates;
import dev.apexstudios.registree.api.Registree;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(NordicFurnitureSet.ID)
public class NordicFurnitureSet {
    public static final String ID = "fantasyfurniture_nordic";
    public static final Registree REGISTREE = Registree.create(ID);
    public static final FurnitureSet FURNITURE_SET = FurnitureTemplates.WOODEN.bake(REGISTREE, "nordic");

    public NordicFurnitureSet(IEventBus modBus) {
        REGISTREE.register(modBus);
    }
}
