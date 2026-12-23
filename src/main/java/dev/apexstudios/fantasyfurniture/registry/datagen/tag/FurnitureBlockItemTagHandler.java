package dev.apexstudios.fantasyfurniture.registry.datagen.tag;

import dev.apexstudios.fantasyfurniture.block.IFurnitureBlock;
import dev.apexstudios.fantasyfurniture.registry.FurnitureEntry;
import java.util.function.Function;
import net.minecraft.data.tags.BlockItemTagsProvider;
import net.minecraft.tags.BlockItemTagId;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

@FunctionalInterface
public interface FurnitureBlockItemTagHandler< TBlock extends Block & IFurnitureBlock> {
    void generate(
            @Nullable DyeColor color,
            FurnitureEntry<TBlock> entry,
            Function<BlockItemTagId, BlockItemTagsProvider.CombinedAppender> tagGetter
    );
}
