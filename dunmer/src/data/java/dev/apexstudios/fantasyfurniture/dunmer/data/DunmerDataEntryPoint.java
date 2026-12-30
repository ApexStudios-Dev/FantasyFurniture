package dev.apexstudios.fantasyfurniture.dunmer.data;

import dev.apexstudios.fantasyfurniture.data.FurnitureDatagenTemplates;
import dev.apexstudios.fantasyfurniture.dunmer.DunmerFurnitureSet;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

@Mod(value = DunmerFurnitureSet.ID, dist = Dist.CLIENT)
public final class DunmerDataEntryPoint {
    static {
        FurnitureDatagenTemplates.WOODEN.bake(DunmerFurnitureSet.REGISTREE, DunmerFurnitureSet.FURNITURE_SET);
    }
}
