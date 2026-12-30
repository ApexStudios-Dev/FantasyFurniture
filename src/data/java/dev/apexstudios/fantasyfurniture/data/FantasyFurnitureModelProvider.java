package dev.apexstudios.fantasyfurniture.data;

import dev.apexstudios.fantasyfurniture.FantasyFurniture;
import dev.apexstudios.fantasyfurniture.FurnitureRegistry;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.data.PackOutput;

final class FantasyFurnitureModelProvider extends FurnitureSetModelProvider {
    FantasyFurnitureModelProvider(PackOutput output) {
        super(output, FantasyFurniture.REGISTREE);
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        furnitureBlock(FurnitureRegistry.PART_BLOCK, blockModels);
    }
}
