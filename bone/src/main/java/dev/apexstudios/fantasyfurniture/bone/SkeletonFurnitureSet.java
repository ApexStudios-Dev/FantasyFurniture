package dev.apexstudios.fantasyfurniture.bone;

import dev.apexstudios.fantasyfurniture.set.FurnitureSet;
import dev.apexstudios.fantasyfurniture.set.FurnitureTemplates;
import dev.apexstudios.registree.api.Registree;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(SkeletonFurnitureSet.ID)
public final class SkeletonFurnitureSet {
    public static final String ID = BoneFurnitureSet.ID + "_skeleton";
    public static final Registree REGISTREE = Registree.create(ID);
    public static final WoodType WOOD_TYPE = new WoodType("bone_skeleton", BlockSetType.DEFAULT_WOOD);
    public static final FurnitureSet FURNITURE_SET = FurnitureTemplates.wooden(WOOD_TYPE).bake(REGISTREE, "bone_skeleton");

    public SkeletonFurnitureSet(IEventBus modBus) {
        REGISTREE.register(modBus);
    }
}
