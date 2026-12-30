package dev.apexstudios.fantasyfurniture.bone.data;

import dev.apexstudios.fantasyfurniture.bone.WitherFurnitureSet;
import dev.apexstudios.fantasyfurniture.data.FurnitureDatagenTemplates;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

@Mod(value = WitherFurnitureSet.ID, dist = Dist.CLIENT)
public final class WitherDataEntryPoint {
    static {
        FurnitureDatagenTemplates.WOODEN.bake(WitherFurnitureSet.REGISTREE, WitherFurnitureSet.FURNITURE_SET);
    }
}
