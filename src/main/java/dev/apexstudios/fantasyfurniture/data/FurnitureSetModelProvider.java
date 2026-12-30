package dev.apexstudios.fantasyfurniture.data;

import dev.apexstudios.apexcore.api.data.ModelProvider;
import dev.apexstudios.fantasyfurniture.client.model.FurnitureBlockStateModelBuilder;
import dev.apexstudios.fantasyfurniture.client.model.FurnitureItemModel;
import dev.apexstudios.fantasyfurniture.set.FurnitureEntry;
import dev.apexstudios.fantasyfurniture.set.FurnitureKey;
import dev.apexstudios.fantasyfurniture.set.FurnitureSet;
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
import org.jspecify.annotations.Nullable;

public class FurnitureSetModelProvider extends ModelProvider {
    private final @Nullable FurnitureSet set;
    private final @Nullable FurnitureDatagenTemplate template;

    public FurnitureSetModelProvider(PackOutput output, Registree registree, @Nullable FurnitureSet set, @Nullable FurnitureDatagenTemplate template) {
        super(output, registree);

        this.set = set;
        this.template = template;
    }

    public FurnitureSetModelProvider(PackOutput output, Registree registree) {
        this(output, registree, null, null);
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        registerFurnitureModels(blockModels, itemModels);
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

    protected final void registerFurnitureModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        if(set == null || template == null) {
            return;
        }

        var context = new FurnitureDatagenContext.Model(set, blockModels, itemModels);
        set.entries().forEach((key, entry) -> runModel(context, key, entry));
    }

    @SuppressWarnings("unchecked")
    private <TEntry extends FurnitureEntry> void runModel(FurnitureDatagenContext.Model context, FurnitureKey<TEntry> key, FurnitureEntry entry) {
        if(template != null) {
            template.runModel(context, key, (TEntry) entry);
        }
    }
}
