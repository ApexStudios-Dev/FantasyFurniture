package dev.apexstudios.fantasyfurniture.registry.datagen.tag;

import dev.apexstudios.fantasyfurniture.registry.datagen.FurnitureSetDatagenConfig;
import java.util.function.Function;
import net.minecraft.data.tags.BlockItemTagsProvider;
import net.minecraft.tags.BlockItemTagId;

final class FurnitureBlockItemTagsProvider extends BlockItemTagsProvider {
    private final FurnitureSetDatagenConfig config;

    FurnitureBlockItemTagsProvider(Function<BlockItemTagId, CombinedAppender> tagSupplier, FurnitureSetDatagenConfig config) {
        super(tagSupplier);

        this.config = config;
    }

    @Override
    protected void run() {
        config.generateBlockItemTags(new FurnitureBlockItemTagProviderContext(this::tag));
    }
}
