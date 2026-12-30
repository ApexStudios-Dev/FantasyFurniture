package dev.apexstudios.fantasyfurniture.bone;

import dev.apexstudios.fantasyfurniture.set.FurnitureSet;
import dev.apexstudios.fantasyfurniture.set.FurnitureTemplates;
import dev.apexstudios.registree.api.Registree;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(WitherFurnitureSet.ID)
public final class WitherFurnitureSet {
    public static final String ID = BoneFurnitureSet.ID + "_wither";
    public static final Registree REGISTREE = Registree.create(ID);
    public static final WoodType WOOD_TYPE = new WoodType("bone_wither", BlockSetType.DEFAULT_WOOD);
    public static final FurnitureSet FURNITURE_SET = FurnitureTemplates.wooden(WOOD_TYPE).bake(REGISTREE, "bone_wither");

    public WitherFurnitureSet(IEventBus modBus) {
        REGISTREE.register(modBus);
    }
}
