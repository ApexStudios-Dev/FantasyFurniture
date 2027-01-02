package dev.apexstudios.fantasyfurniture.data;

import dev.apexstudios.fantasyfurniture.FurnitureTags;
import dev.apexstudios.fantasyfurniture.block.FurnitureBlock;
import dev.apexstudios.fantasyfurniture.set.FurnitureSet;
import java.util.Collection;
import java.util.function.Function;
import net.minecraft.data.tags.BlockItemTagsProvider;
import net.minecraft.tags.BlockItemTagId;

final class FurnitureSetBlockItemTagsProvider extends BlockItemTagsProvider {
    private final Collection<FurnitureSet> sets;
    private final FurnitureDatagenTemplate template;

    FurnitureSetBlockItemTagsProvider(
            Function<BlockItemTagId, CombinedAppender> tagSupplier,
            Collection<FurnitureSet> sets,
            FurnitureDatagenTemplate template
    ) {
        super(tagSupplier);

        this.sets = sets;
        this.template = template;
    }

    @Override
    protected void run() {
        for(var set : sets) {
            set.entries().forEach((key, entry) -> {
                for(var tagId : template.blockItemTagsFor(key)) {
                    tag(tagId).add(entry.blockItemId());
                }

                entry.blocks().forEach(block -> {
                    if(block.value() instanceof FurnitureBlock) {
                        tag(FurnitureTags.BlockItems.FURNITURE).add(entry.blockItemId());
                    }
                });
            });
        }
    }
}
