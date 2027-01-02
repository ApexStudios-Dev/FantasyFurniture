package dev.apexstudios.fantasyfurniture.data;

import dev.apexstudios.fantasyfurniture.FurnitureRegistry;
import dev.apexstudios.fantasyfurniture.block.FurnitureBlock;
import dev.apexstudios.fantasyfurniture.set.FurnitureSet;
import dev.apexstudios.fantasyfurniture.util.FurnitureModelHelper;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.DataMapProvider;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

final class FurnitureSetDataMapProvider extends DataMapProvider {
    private final Collection<FurnitureSet> sets;
    private final FurnitureDatagenTemplate template;

    FurnitureSetDataMapProvider(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> lookupProvider,
            Collection<FurnitureSet> sets,
            FurnitureDatagenTemplate template
    ) {
        super(output, lookupProvider);

        this.sets = sets;
        this.template = template;
    }

    @Override
    protected void gather(HolderLookup.Provider registries) {
        for(var set : sets) {
            set.entries().forEach((key, entry) -> {
                var placementRotation = template.placementRotationFor(key);
                var flammable = template.flammableFor(key);
                var particles = template.particlesFor(key);
                var lightCells = template.lightCellsFor(key);

                for(var block : entry.blocks()) {
                    if(block.value() instanceof FurnitureBlock) {
                        var modelId = FurnitureModelHelper.getModelId(block);
                        builder(FurnitureRegistry.DATA_MAP).add(block, new FurnitureDefinition(modelId, placementRotation, particles, lightCells), false);
                    }

                    if(flammable != null) {
                        builder(NeoForgeDataMaps.FLAMMABLE).add(block, flammable, false);
                    }
                }
            });
        }
    }
}
