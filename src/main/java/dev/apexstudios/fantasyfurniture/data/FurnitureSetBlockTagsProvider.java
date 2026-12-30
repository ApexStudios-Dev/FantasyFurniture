package dev.apexstudios.fantasyfurniture.data;

import dev.apexstudios.fantasyfurniture.block.FurnitureBlock;
import dev.apexstudios.fantasyfurniture.set.FurnitureEntry;
import dev.apexstudios.fantasyfurniture.set.FurnitureSet;
import dev.apexstudios.fantasyfurniture.util.FurnitureModelHelper;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.BlockItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;

public class FurnitureSetBlockTagsProvider extends TagsProvider<Block> {
    private final FurnitureSet set;
    private final FurnitureDatagenTemplate template;

    protected FurnitureSetBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, FurnitureSet set, FurnitureDatagenTemplate template) {
        super(output, Registries.BLOCK, lookupProvider);

        this.set = set;
        this.template = template;
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        addFurnitureTags(registries);
    }

    protected final void addFurnitureTags(HolderLookup.Provider registries) {
        new FurnitureSetBlockItemTagsProvider(tagId -> BlockItemTagsProvider.wrapForBlocks(tag(tagId.block())), set, template).run();

        set.entries().forEach((key, entry) -> {
            for(var tagKey : template.blockTagsFor(key)) {
                tag(tagKey).add(entry.primaryBlock().key());
            }

            if(entry instanceof FurnitureEntry.Sign sign) {
                tag(BlockTags.WALL_SIGNS).add(sign.wallBlock().key());
            } else if(entry instanceof FurnitureEntry.HangingSign hangingSign) {
                tag(BlockTags.WALL_HANGING_SIGNS).add(hangingSign.wallBlock().key());
            }

            entry.blocks().forEach(block -> {
                if(block.value() instanceof FurnitureBlock) {
                    var derived = FurnitureShapeDeriver.deriveFromResourceManager(FurnitureModelHelper.getModelId(block));
                    if(derived.cells().size() > 1) {
                        tag(Tags.Blocks.RELOCATION_NOT_SUPPORTED).add(block.key());
                    }
                }
            });
        });
    }
}
