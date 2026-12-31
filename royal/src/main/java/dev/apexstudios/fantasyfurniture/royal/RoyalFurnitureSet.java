package dev.apexstudios.fantasyfurniture.royal;

import dev.apexstudios.fantasyfurniture.set.FurnitureSet;
import dev.apexstudios.fantasyfurniture.set.FurnitureTemplates;
import dev.apexstudios.registree.api.Registree;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(RoyalFurnitureSet.ID)
public class RoyalFurnitureSet {
    public static final String ID = "fantasyfurniture_royal";
    public static final Registree REGISTREE = Registree.create(ID);
    // TODO: wool/brick set
    public static final FurnitureSet FURNITURE_SET = FurnitureTemplates.WOODEN.bake(REGISTREE, "royal");

    public RoyalFurnitureSet(IEventBus modBus) {
        REGISTREE.register(modBus);
    }
}
