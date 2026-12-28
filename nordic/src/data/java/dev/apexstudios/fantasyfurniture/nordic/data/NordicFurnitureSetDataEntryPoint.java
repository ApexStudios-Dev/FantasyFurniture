package dev.apexstudios.fantasyfurniture.nordic.data;

import dev.apexstudios.fantasyfurniture.nordic.NordicFurnitureSet;
import dev.apexstudios.fantasyfurniture.registry.FurnitureKeys;
import dev.apexstudios.fantasyfurniture.registry.datagen.FurnitureSetDatagenConfig;
import dev.apexstudios.fantasyfurniture.registry.datagen.model.FurnitureModels;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

@Mod(value = NordicFurnitureSet.ID, dist = Dist.CLIENT)
public final class NordicFurnitureSetDataEntryPoint {
    public NordicFurnitureSetDataEntryPoint() {
        FurnitureSetDatagenConfig.builder(NordicFurnitureSet.FURNITURE_SET)
                .models(models -> models
                        .replaceActions(FurnitureKeys.BED_DOUBLE, FurnitureModels.multiBlockFacing())
                        .replaceActions(FurnitureKeys.BED_SINGLE, FurnitureModels.multiBlockFacing())
                        .replaceActions(FurnitureKeys.BOOKSHELF, FurnitureModels.multiBlock())
                        .replaceActions(FurnitureKeys.CHAIR, FurnitureModels.multiBlock())
                        .replaceActions(FurnitureKeys.CHEST, FurnitureModels.multiBlock())
                        .replaceActions(FurnitureKeys.DESK, FurnitureModels.multiBlock())
                        .replaceActions(FurnitureKeys.DOOR_DOUBLE, FurnitureModels.doorMultiBlock())
                        .replaceActions(FurnitureKeys.DOOR_SINGLE, FurnitureModels.doorMultiBlock())
                        .replaceActions(FurnitureKeys.DRESSER, FurnitureModels.multiBlock())
                        .replaceActions(FurnitureKeys.FLOOR_LIGHT, FurnitureModels.multiBlock())
                        .replaceActions(FurnitureKeys.WARDROBE, FurnitureModels.multiBlock())
                        .replaceActions(FurnitureKeys.PAINTING_WIDE, FurnitureModels.multiBlock())
                )
                .build(NordicFurnitureSet.REGISTREE);
    }
}
