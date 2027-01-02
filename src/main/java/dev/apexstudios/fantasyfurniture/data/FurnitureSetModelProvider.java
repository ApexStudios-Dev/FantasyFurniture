package dev.apexstudios.fantasyfurniture.data;

import dev.apexstudios.apexcore.api.data.ModelProvider;
import dev.apexstudios.fantasyfurniture.set.FurnitureEntry;
import dev.apexstudios.fantasyfurniture.set.FurnitureKey;
import dev.apexstudios.fantasyfurniture.set.FurnitureSet;
import dev.apexstudios.registree.api.Registree;
import java.util.Collection;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.data.PackOutput;

final class FurnitureSetModelProvider extends ModelProvider {
    private final Collection<FurnitureSet> sets;
    private final FurnitureDatagenTemplate template;

    public FurnitureSetModelProvider(PackOutput output, Registree registree, Collection<FurnitureSet> sets, FurnitureDatagenTemplate template) {
        super(output, registree);

        this.sets = sets;
        this.template = template;
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        for(var set : sets) {
            var context = new FurnitureDatagenContext.Model(set, blockModels, itemModels);
            set.entries().forEach((key, entry) -> runModel(context, key, entry));
        }
    }

    @SuppressWarnings("unchecked")
    private <TEntry extends FurnitureEntry> void runModel(FurnitureDatagenContext.Model context, FurnitureKey<TEntry> key, FurnitureEntry entry) {
        if(template != null) {
            template.runModel(context, key, (TEntry) entry);
        }
    }
}
