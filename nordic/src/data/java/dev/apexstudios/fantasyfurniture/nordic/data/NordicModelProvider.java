package dev.apexstudios.fantasyfurniture.nordic.data;

import dev.apexstudios.apexcore.api.data.ModelProvider;
import dev.apexstudios.fantasyfurniture.client.model.FurnitureBlockStateModelBuilder;
import dev.apexstudios.fantasyfurniture.client.model.FurnitureItemModel;
import dev.apexstudios.fantasyfurniture.nordic.NordicFurnitureSet;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Block;

final class NordicModelProvider extends ModelProvider {
    NordicModelProvider(PackOutput output) {
        super(output, NordicFurnitureSet.REGISTREE);
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        horizontalBlock(NordicFurnitureSet.TEST_BENCH, blockModels, itemModels);
        horizontalBlock(NordicFurnitureSet.TEST_BOOKSHELF, blockModels, itemModels);
    }

    private void horizontalBlock(Holder<Block> holder, BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        blockModels.blockStateOutput.accept(MultiVariantGenerator
                .dispatch(holder.value(), MultiVariant.of(new FurnitureBlockStateModelBuilder()))
                .with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING)
        );

        itemModels.itemModelOutput.accept(holder.value().asItem(), FurnitureItemModel.Unbaked.DEFAULT);
    }
}
