package dev.apexstudios.fantasyfurniture.registry.datagen.tag;

import dev.apexstudios.fantasyfurniture.registry.datagen.FurnitureSetDatagenConfig;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.BlockItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.world.level.block.Block;

public class FurnitureBlockTagsProvider extends TagsProvider<Block> {
    private final FurnitureSetDatagenConfig config;

    public FurnitureBlockTagsProvider(PackOutput output, FurnitureSetDatagenConfig config, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, Registries.BLOCK, lookupProvider);

        this.config = config;
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        addFurnitureTags(registries);
    }

    protected final void addFurnitureTags(HolderLookup.Provider registries) {
        new FurnitureBlockItemTagsProvider(tagId -> BlockItemTagsProvider.wrapForBlocks(tag(tagId.block())), config).run();
        config.set().forEach(blocks -> blocks.forEach(entry -> tag(config.mineableTag()).add(entry.blockId())));
        FurnitureTagHandlers.BLOCK.generate(this, registries, config);
    }
}
