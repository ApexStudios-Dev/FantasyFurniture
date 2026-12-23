package dev.apexstudios.fantasyfurniture.registry.datagen.loot;

import dev.apexstudios.fantasyfurniture.block.IFurnitureBlock;
import dev.apexstudios.fantasyfurniture.registry.FurnitureEntry;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

@FunctionalInterface
public interface FurnitureBlockLootHandler<TBlock extends Block & IFurnitureBlock> {
    void generate(
            FurnitureBlockLootProvider provider,
            @Nullable DyeColor color,
            FurnitureEntry<TBlock> entry
    );
}
