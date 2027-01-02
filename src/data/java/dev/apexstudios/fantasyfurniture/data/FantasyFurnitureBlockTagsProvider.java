package dev.apexstudios.fantasyfurniture.data;

import dev.apexstudios.fantasyfurniture.FurnitureRegistry;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;

final class FantasyFurnitureBlockTagsProvider extends TagsProvider<Block> {
    FantasyFurnitureBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, Registries.BLOCK, lookupProvider);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        tag(Tags.Blocks.RELOCATION_NOT_SUPPORTED).add(FurnitureRegistry.PART_BLOCK.key());
    }
}
