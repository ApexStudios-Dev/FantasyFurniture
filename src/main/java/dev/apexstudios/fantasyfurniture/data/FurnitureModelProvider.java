package dev.apexstudios.fantasyfurniture.data;

import dev.apexstudios.apexcore.api.data.ModelProvider;
import dev.apexstudios.fantasyfurniture.client.model.FurnitureBlockStateModelBuilder;
import dev.apexstudios.fantasyfurniture.client.model.FurnitureItemModel;
import dev.apexstudios.registree.api.Registree;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

public abstract class FurnitureModelProvider extends ModelProvider {
    protected FurnitureModelProvider(PackOutput output, Registree registree) {
        super(output, registree);
    }

    protected void furnitureBlock(Supplier<? extends Block> block, UnaryOperator<MultiVariantGenerator> modifier, BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        furnitureBlock(block, modifier, blockModels);
        furnitureItem(block.get(), itemModels);
    }

    protected void furnitureBlock(Supplier<? extends Block> block, BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        furnitureBlock(block, blockModels);
        furnitureItem(block.get(), itemModels);
    }

    protected void furnitureBlock(Supplier<? extends Block> block, UnaryOperator<MultiVariantGenerator> modifier, BlockModelGenerators blockModels) {
        blockModels.blockStateOutput.accept(modifier.apply(MultiVariantGenerator.dispatch(block.get(), MultiVariant.of(new FurnitureBlockStateModelBuilder()))));
    }

    protected void furnitureBlock(Supplier<? extends Block> block, BlockModelGenerators blockModels) {
        furnitureBlock(block, UnaryOperator.identity(), blockModels);
    }

    protected void furnitureItem(ItemLike item, ItemModelGenerators itemModels) {
        itemModels.itemModelOutput.accept(item.asItem(), FurnitureItemModel.Unbaked.DEFAULT);
    }
}
