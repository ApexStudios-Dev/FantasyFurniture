package dev.apexstudios.fantasyfurniture.data;

import dev.apexstudios.fantasyfurniture.set.FurnitureSet;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.BlockItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.world.item.Item;

final class FurnitureSetItemTagsProvider extends TagsProvider<Item> {
    private final Collection<FurnitureSet> sets;
    private final FurnitureDatagenTemplate template;

    FurnitureSetItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, Collection<FurnitureSet> sets, FurnitureDatagenTemplate template) {
        super(output, Registries.ITEM, lookupProvider);

        this.sets = sets;
        this.template = template;
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        new FurnitureSetBlockItemTagsProvider(tagId -> BlockItemTagsProvider.wrapForItems(tag(tagId.item())), sets, template).run();

        for(var set : sets) {
            set.entries().forEach((key, entry) -> {
                for(var tagKey : template.itemTagsFor(key)) {
                    tag(tagKey).add(entry.primaryItem().key());
                }
            });
        }
    }
}
