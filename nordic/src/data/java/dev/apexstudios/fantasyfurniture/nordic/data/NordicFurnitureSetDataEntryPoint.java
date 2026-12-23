package dev.apexstudios.fantasyfurniture.nordic.data;

import dev.apexstudios.fantasyfurniture.nordic.NordicFurnitureSet;
import dev.apexstudios.fantasyfurniture.registry.datagen.FurnitureSetDatagenConfig;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

@Mod(value = NordicFurnitureSet.ID, dist = Dist.CLIENT)
public final class NordicFurnitureSetDataEntryPoint {
    public NordicFurnitureSetDataEntryPoint() {
        FurnitureSetDatagenConfig.registerDefaultHandlers();
        FurnitureSetDatagenConfig.builder(NordicFurnitureSet.FURNITURE_SET).build(NordicFurnitureSet.REGISTREE);
    }
}
