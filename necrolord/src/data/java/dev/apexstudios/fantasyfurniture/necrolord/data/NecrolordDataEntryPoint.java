package dev.apexstudios.fantasyfurniture.necrolord.data;

import dev.apexstudios.fantasyfurniture.data.FurnitureDatagenTemplates;
import dev.apexstudios.fantasyfurniture.necrolord.NecrolordFurnitureSet;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

@Mod(value = NecrolordFurnitureSet.ID, dist = Dist.CLIENT)
public final class NecrolordDataEntryPoint {
    static {
        FurnitureDatagenTemplates.WOODEN.bake(NecrolordFurnitureSet.REGISTREE, NecrolordFurnitureSet.FURNITURE_SET);
    }
}
