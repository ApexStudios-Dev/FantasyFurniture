package dev.apexstudios.fantasyfurniture.bone.data;

import dev.apexstudios.fantasyfurniture.bone.SkeletonFurnitureSet;
import dev.apexstudios.fantasyfurniture.data.FurnitureDatagenTemplates;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

@Mod(value = SkeletonFurnitureSet.ID, dist = Dist.CLIENT)
public final class SkeletonDataEntryPoint {
    static {
        FurnitureDatagenTemplates.WOODEN.bake(SkeletonFurnitureSet.REGISTREE, SkeletonFurnitureSet.FURNITURE_SET);
    }
}
