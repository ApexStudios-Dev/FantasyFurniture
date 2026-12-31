package dev.apexstudios.fantasyfurniture.dunmer;

import dev.apexstudios.fantasyfurniture.set.FurnitureSet;
import dev.apexstudios.fantasyfurniture.set.FurnitureTemplates;
import dev.apexstudios.registree.api.Registree;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(DunmerFurnitureSet.ID)
public class DunmerFurnitureSet {
    public static final String ID = "fantasyfurniture_dunmer";
    public static final Registree REGISTREE = Registree.create(ID);
    public static final FurnitureSet FURNITURE_SET = FurnitureTemplates.WOODEN.bake(REGISTREE, "dunmer");

    public DunmerFurnitureSet(IEventBus modBus) {
        REGISTREE.register(modBus);
    }
}
