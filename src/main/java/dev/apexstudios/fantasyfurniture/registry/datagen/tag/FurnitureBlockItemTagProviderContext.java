package dev.apexstudios.fantasyfurniture.registry.datagen.tag;

import java.util.function.Function;
import net.minecraft.data.tags.BlockItemTagsProvider;
import net.minecraft.tags.BlockItemTagId;

public record FurnitureBlockItemTagProviderContext(
        Function<BlockItemTagId, BlockItemTagsProvider.CombinedAppender> tagGetter
) {
    public BlockItemTagsProvider.CombinedAppender tag(BlockItemTagId tagId) {
        return tagGetter.apply(tagId);
    }
}
