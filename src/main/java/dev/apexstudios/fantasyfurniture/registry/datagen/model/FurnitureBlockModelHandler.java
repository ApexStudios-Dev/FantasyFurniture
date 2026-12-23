package dev.apexstudios.fantasyfurniture.registry.datagen.model;

import dev.apexstudios.fantasyfurniture.block.IFurnitureBlock;
import dev.apexstudios.fantasyfurniture.registry.FurnitureEntry;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

@FunctionalInterface
public interface FurnitureBlockModelHandler<TBlock extends Block & IFurnitureBlock> {
    void generate(
            BlockModelGenerators blockModels,
            ItemModelGenerators itemModels,
            @Nullable String variant,
            @Nullable DyeColor color,
            FurnitureEntry<TBlock> entry
    );
}
