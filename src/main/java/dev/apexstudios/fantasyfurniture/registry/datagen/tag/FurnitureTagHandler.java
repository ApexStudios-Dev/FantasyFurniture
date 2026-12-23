package dev.apexstudios.fantasyfurniture.registry.datagen.tag;

import dev.apexstudios.fantasyfurniture.block.IFurnitureBlock;
import dev.apexstudios.fantasyfurniture.registry.FurnitureEntry;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

@FunctionalInterface
public interface FurnitureTagHandler<TRegistry, TBlock extends Block & IFurnitureBlock> {
    void generate(
            TagsProvider<TRegistry> provider,
            HolderLookup.Provider registries,
            @Nullable DyeColor color,
            FurnitureEntry<TBlock> entry
    );
}
