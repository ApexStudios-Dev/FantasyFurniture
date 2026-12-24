package dev.apexstudios.fantasyfurniture.registry.datagen.model;

import dev.apexstudios.apexcore.api.data.ModelProvider;
import dev.apexstudios.fantasyfurniture.registry.datagen.FurnitureSetDatagenConfig;
import dev.apexstudios.registree.api.Registree;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.data.PackOutput;

public class FurnitureModelProvider extends ModelProvider {
    private final FurnitureSetDatagenConfig config;

    public FurnitureModelProvider(PackOutput output, FurnitureSetDatagenConfig config, Registree registree) {
        super(output, registree);

        this.config = config;
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        registerFurnitureModels(blockModels, itemModels);
    }

    protected final void registerFurnitureModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        config.generateModels(new ModelProviderContext(blockModels, itemModels));
    }
}
