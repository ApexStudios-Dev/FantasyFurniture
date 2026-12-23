package dev.apexstudios.fantasyfurniture.registry.datagen.datamap;

import dev.apexstudios.fantasyfurniture.block.IFurnitureBlock;
import dev.apexstudios.fantasyfurniture.registry.FurnitureEntry;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.DataMapProvider;
import org.jspecify.annotations.Nullable;

@FunctionalInterface
public interface FurnitureDataMapHandler<TBlock extends Block & IFurnitureBlock> {
    void generate(
            DataMapProvider provider,
            HolderLookup.Provider registries,
            @Nullable DyeColor color,
            FurnitureEntry<TBlock> entry
    );
}
