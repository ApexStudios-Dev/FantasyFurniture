package dev.apexstudios.fantasyfurniture.nordic;

import dev.apexstudios.fantasyfurniture.registry.FurnitureBundles;
import dev.apexstudios.fantasyfurniture.registry.FurnitureSet;
import dev.apexstudios.registree.api.Registree;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(NordicFurnitureSet.ID)
public class NordicFurnitureSet {
    public static final String ID = "fantasyfurniture_nordic";
    public static final Registree REGISTREE = Registree.create(ID);

    public static final FurnitureSet FURNITURE_SET = FurnitureSet.builder("nordic")
            .prefixId(false)
            .withBundle(FurnitureBundles.CORE)
            .withBundle(FurnitureBundles.WOOL_SET)
            .withBundle(FurnitureBundles.OAK_WOOD_TYPE)
            .build(REGISTREE);

    public NordicFurnitureSet(IEventBus modBus) {
        REGISTREE.register(modBus);
    }
}
