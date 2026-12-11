package dev.apexstudios.fantasyfurniture.decorations.data;

import dev.apexstudios.fantasyfurniture.decorations.common.DecorationsFurnitureModule;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.BlockItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.world.item.Item;

final class DFItemTagsProvider extends TagsProvider<Item> {
    DFItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, Registries.ITEM, lookupProvider, DecorationsFurnitureModule.ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        new DFBlockItemTagsProvider(tagId -> BlockItemTagsProvider.wrapForItems(tag(tagId.item()))).run();
    }
}
