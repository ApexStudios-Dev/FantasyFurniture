package dev.apexstudios.fantasyfurniture.royal.data;

import dev.apexstudios.fantasyfurniture.data.FurnitureDatagenTemplates;
import dev.apexstudios.fantasyfurniture.royal.RoyalFurnitureSet;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

@Mod(value = RoyalFurnitureSet.ID, dist = Dist.CLIENT)
public final class RoyalDataEntryPoint {
    static {
        FurnitureDatagenTemplates.WOODEN.bake(RoyalFurnitureSet.REGISTREE, RoyalFurnitureSet.FURNITURE_SET);
    }
}
