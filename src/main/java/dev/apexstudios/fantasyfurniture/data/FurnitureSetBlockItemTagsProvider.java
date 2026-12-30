package dev.apexstudios.fantasyfurniture.data;

import dev.apexstudios.fantasyfurniture.FurnitureTags;
import dev.apexstudios.fantasyfurniture.block.FurnitureBlock;
import dev.apexstudios.fantasyfurniture.set.FurnitureSet;
import java.util.function.Function;
import net.minecraft.data.tags.BlockItemTagsProvider;
import net.minecraft.tags.BlockItemTagId;

final class FurnitureSetBlockItemTagsProvider extends BlockItemTagsProvider {
    private final FurnitureSet set;
    private final FurnitureDatagenTemplate template;

    FurnitureSetBlockItemTagsProvider(
            Function<BlockItemTagId, CombinedAppender> tagSupplier,
            FurnitureSet set,
            FurnitureDatagenTemplate template
    ) {
        super(tagSupplier);

        this.set = set;
        this.template = template;
    }

    @Override
    protected void run() {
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
