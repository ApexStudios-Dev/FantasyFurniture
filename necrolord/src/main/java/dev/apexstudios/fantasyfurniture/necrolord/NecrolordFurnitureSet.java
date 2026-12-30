package dev.apexstudios.fantasyfurniture.necrolord;

import dev.apexstudios.fantasyfurniture.set.FurnitureSet;
import dev.apexstudios.fantasyfurniture.set.FurnitureTemplates;
import dev.apexstudios.registree.api.Registree;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(NecrolordFurnitureSet.ID)
public class NecrolordFurnitureSet {
    public static final String ID = "fantasyfurniture_necrolord";
    public static final Registree REGISTREE = Registree.create(ID);
    public static final WoodType WOOD_TYPE = new WoodType("necrolord", BlockSetType.DEFAULT_WOOD);
    public static final FurnitureSet FURNITURE_SET = FurnitureTemplates.wooden(WOOD_TYPE).bake(REGISTREE, "necrolord");

    public NecrolordFurnitureSet(IEventBus modBus) {
        REGISTREE.register(modBus);
    }
}
