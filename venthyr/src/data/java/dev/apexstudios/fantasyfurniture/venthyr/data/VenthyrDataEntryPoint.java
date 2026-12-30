package dev.apexstudios.fantasyfurniture.venthyr.data;

import dev.apexstudios.fantasyfurniture.data.FurnitureDatagenTemplates;
import dev.apexstudios.fantasyfurniture.venthyr.VenthyrFurnitureSet;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

@Mod(value = VenthyrFurnitureSet.ID, dist = Dist.CLIENT)
public final class VenthyrDataEntryPoint {
    static {
        FurnitureDatagenTemplates.WOODEN.bake(VenthyrFurnitureSet.REGISTREE, VenthyrFurnitureSet.FURNITURE_SET);
    }
}
