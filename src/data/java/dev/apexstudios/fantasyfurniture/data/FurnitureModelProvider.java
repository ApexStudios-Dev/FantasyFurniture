package dev.apexstudios.fantasyfurniture.data;

import dev.apexstudios.apexcore.api.data.ModelProvider;
import dev.apexstudios.fantasyfurniture.FantasyFurniture;
import dev.apexstudios.fantasyfurniture.FurnitureRegistry;
import dev.apexstudios.fantasyfurniture.client.model.FurnitureBlockStateModelBuilder;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.data.PackOutput;

final class FurnitureModelProvider extends ModelProvider {
    FurnitureModelProvider(PackOutput output) {
        super(output, FantasyFurniture.REGISTREE);
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(
                FurnitureRegistry.PART_BLOCK.value(),
                MultiVariant.of(new FurnitureBlockStateModelBuilder())
        ));
    }
}
