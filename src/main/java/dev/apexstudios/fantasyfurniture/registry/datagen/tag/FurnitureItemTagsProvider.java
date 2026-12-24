package dev.apexstudios.fantasyfurniture.registry.datagen.tag;

import dev.apexstudios.fantasyfurniture.registry.datagen.FurnitureSetDatagenConfig;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.BlockItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.world.item.Item;

public class FurnitureItemTagsProvider extends TagsProvider<Item> {
    private final FurnitureSetDatagenConfig config;

    public FurnitureItemTagsProvider(PackOutput output, FurnitureSetDatagenConfig config, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, Registries.ITEM, lookupProvider);

        this.config = config;
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        addFurnitureTags(registries);
    }

    protected final void addFurnitureTags(HolderLookup.Provider registries) {
        new FurnitureBlockItemTagsProvider(tagId -> BlockItemTagsProvider.wrapForItems(tag(tagId.item())), config).run();
        config.generateItemTags(new FurnitureTagProviderContext<>(this, registries));
    }
}
