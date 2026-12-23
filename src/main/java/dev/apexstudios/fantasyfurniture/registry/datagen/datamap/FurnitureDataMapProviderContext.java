package dev.apexstudios.fantasyfurniture.registry.datagen.datamap;

import net.minecraft.core.HolderLookup;
import net.neoforged.neoforge.common.data.DataMapProvider;
import net.neoforged.neoforge.registries.datamaps.AdvancedDataMapType;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.DataMapValueRemover;

public record FurnitureDataMapProviderContext(
        DataMapProvider provider,
        HolderLookup.Provider registries
) {
    public <TType, TRegistry> DataMapProvider.Builder<TType, TRegistry> builder(DataMapType<TRegistry, TType> type) {
        return provider.builder(type);
    }

    public <TType, TRegistry, TRemover extends DataMapValueRemover<TRegistry, TType>> DataMapProvider.AdvancedBuilder<TType, TRegistry, TRemover> builder(AdvancedDataMapType<TRegistry, TType, TRemover> type) {
        return provider.builder(type);
    }
}
