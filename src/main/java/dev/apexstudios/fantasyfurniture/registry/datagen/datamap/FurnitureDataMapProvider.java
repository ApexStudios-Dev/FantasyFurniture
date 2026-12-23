package dev.apexstudios.fantasyfurniture.registry.datagen.datamap;

import dev.apexstudios.fantasyfurniture.registry.datagen.FurnitureSetDatagenConfig;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.DataMapProvider;

public class FurnitureDataMapProvider extends DataMapProvider {
    private final FurnitureSetDatagenConfig config;

    public FurnitureDataMapProvider(PackOutput packOutput, FurnitureSetDatagenConfig config, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(packOutput, lookupProvider);

        this.config = config;
    }

    @Override
    protected void gather(HolderLookup.Provider provider) {
        gatherFurniture(provider);
    }

    protected final void gatherFurniture(HolderLookup.Provider registries) {
        config.generateDataMaps(new FurnitureDataMapProviderContext(this, registries));
    }
}
