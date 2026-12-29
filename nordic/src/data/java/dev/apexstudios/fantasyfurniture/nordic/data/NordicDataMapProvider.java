package dev.apexstudios.fantasyfurniture.nordic.data;

import dev.apexstudios.fantasyfurniture.data.FurnitureDataMaps;
import dev.apexstudios.fantasyfurniture.data.FurnitureDefinition;
import dev.apexstudios.fantasyfurniture.nordic.NordicFurnitureSet;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.neoforged.neoforge.common.data.DataMapProvider;

final class NordicDataMapProvider extends DataMapProvider {
    NordicDataMapProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(packOutput, lookupProvider);
    }

    @Override
    protected void gather(HolderLookup.Provider provider) {
        block(NordicFurnitureSet.TEST_BENCH, BlockSoundSets.WOOD);
        block(NordicFurnitureSet.TEST_BOOKSHELF, BlockSoundSets.WOOD);
    }

    private void block(Holder<Block> holder, ResourceKey<BlockSoundSet> soundSet) {
        builder(FurnitureDataMaps.FURNITURE).add(
                holder,
                new FurnitureDefinition(
                        holder.key().identifier(),
                        Optional.of(soundSet)
                ),
                false
        );
    }
}
