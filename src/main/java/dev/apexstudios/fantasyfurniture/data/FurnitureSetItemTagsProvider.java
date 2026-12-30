package dev.apexstudios.fantasyfurniture.data;

import dev.apexstudios.fantasyfurniture.set.FurnitureSet;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.BlockItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.world.item.Item;

public class FurnitureSetItemTagsProvider extends TagsProvider<Item> {
    private final FurnitureSet set;
    private final FurnitureDatagenTemplate template;

    protected FurnitureSetItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, FurnitureSet set, FurnitureDatagenTemplate template) {
        super(output, Registries.ITEM, lookupProvider);

        this.set = set;
        this.template = template;
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        addFurnitureTags(registries);
    }

    protected final void addFurnitureTags(HolderLookup.Provider registries) {
        new FurnitureSetBlockItemTagsProvider(tagId -> BlockItemTagsProvider.wrapForItems(tag(tagId.item())), set, template).run();

        set.entries().forEach((key, entry) -> {
            for(var tagKey : template.itemTagsFor(key)) {
                tag(tagKey).add(entry.primaryItem().key());
            }
        });
    }
}
