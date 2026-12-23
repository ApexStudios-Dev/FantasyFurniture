package dev.apexstudios.fantasyfurniture.registry.datagen.tag;

import dev.apexstudios.fantasyfurniture.block.IFurnitureBlock;
import dev.apexstudios.fantasyfurniture.registry.FurnitureEntry;
import dev.apexstudios.fantasyfurniture.registry.FurnitureKeys;
import dev.apexstudios.fantasyfurniture.registry.datagen.FurnitureDatagenHandler;
import dev.apexstudios.fantasyfurniture.registry.datagen.FurnitureDatagenTracker;
import java.util.function.Function;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockItemTagId;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public interface FurnitureTags {
    static <TBlock extends Block & IFurnitureBlock> FurnitureDatagenHandler.Action<FurnitureBlockItemTagProviderContext, TBlock> tag(BlockItemTagId tagId, boolean optional) {
        return (context, entry) -> {
            var tag = context.tag(tagId);

            if(optional) {
                tag.addOptional(entry.entry().blockItemId());
            } else {
                tag.add(entry.entry().blockItemId());
            }
        };
    }

    static <TBlock extends Block & IFurnitureBlock> FurnitureDatagenHandler.Action<FurnitureBlockItemTagProviderContext, TBlock> tag(BlockItemTagId tagId) {
        return tag(tagId, false);
    }

    static <TRegistry, TBlock extends Block & IFurnitureBlock> FurnitureDatagenHandler.Action<FurnitureTagProviderContext<TRegistry>, TBlock> tag(TagKey<TRegistry> tag, boolean optional, Function<FurnitureEntry<TBlock>, ResourceKey<TRegistry>> keyGetter) {
        return (context, entry) -> {
            var builder = context.tag(tag);
            var key = keyGetter.apply(entry.entry());

            if(optional) {
                builder.addOptional(key);
            } else {
                builder.add(key);
            }
        };
    }

    static <TRegistry, TBlock extends Block & IFurnitureBlock> FurnitureDatagenHandler.Action<FurnitureTagProviderContext<TRegistry>, TBlock> tag(TagKey<TRegistry> tag, Function<FurnitureEntry<TBlock>, ResourceKey<TRegistry>> keyGetter) {
        return tag(tag, false, keyGetter);
    }

    static <TBlock extends Block & IFurnitureBlock> FurnitureDatagenHandler.Action<FurnitureTagProviderContext<Block>, TBlock> blockTag(TagKey<Block> tag, boolean optional) {
        return tag(tag, optional, FurnitureEntry::blockId);
    }

    static <TBlock extends Block & IFurnitureBlock> FurnitureDatagenHandler.Action<FurnitureTagProviderContext<Block>, TBlock> blockTag(TagKey<Block> tag) {
        return blockTag(tag, false);
    }

    static <TBlock extends Block & IFurnitureBlock> FurnitureDatagenHandler.Action<FurnitureTagProviderContext<Item>, TBlock> itemTag(TagKey<Item> tag, boolean optional) {
        return tag(tag, optional, FurnitureEntry::itemId);
    }

    static <TBlock extends Block & IFurnitureBlock> FurnitureDatagenHandler.Action<FurnitureTagProviderContext<Item>, TBlock> itemTag(TagKey<Item> tag) {
        return itemTag(tag, false);
    }

    static FurnitureDatagenTracker.Builder<FurnitureBlockItemTagProviderContext, BlockItemTagId> registerDefaults(FurnitureDatagenTracker.Builder<FurnitureBlockItemTagProviderContext, BlockItemTagId> blockItemTags) {
        return blockItemTags.add(FurnitureKeys.PLANKS, BlockItemTags.PLANKS)
                .add(FurnitureKeys.STAIRS, BlockItemTags.WOODEN_STAIRS)
                .add(FurnitureKeys.SLAB, BlockItemTags.WOODEN_SLABS)
                .add(FurnitureKeys.FENCE, BlockItemTags.WOODEN_FENCES)
                .add(FurnitureKeys.FENCE_GATE, BlockItemTags.FENCE_GATES)
                .add(FurnitureKeys.TRAPDOOR, BlockItemTags.WOODEN_TRAPDOORS)
                .add(FurnitureKeys.PRESSURE_PLATE, BlockItemTags.WOODEN_PRESSURE_PLATES)
                .add(FurnitureKeys.SIGN, BlockItemTags.SIGNS)
                .add(FurnitureKeys.HANGING_SIGN, BlockItemTags.HANGING_SIGNS)
                .add(FurnitureKeys.WOOL, BlockItemTags.WOOL)
                .add(FurnitureKeys.CARPET, BlockItemTags.WOOL_CARPETS)
                .add(FurnitureKeys.BED_SINGLE, BlockItemTags.BEDS)
                .add(FurnitureKeys.BED_DOUBLE, BlockItemTags.BEDS);
    }

    static FurnitureDatagenTracker.Builder<FurnitureTagProviderContext<Block>, TagKey<Block>> registerBlockDefaults(FurnitureDatagenTracker.Builder<FurnitureTagProviderContext<Block>, TagKey<Block>> tags) {
        return tags.addAction(FurnitureKeys.SIGN, (context, entry) -> context.tag(BlockTags.WALL_SIGNS).add(((FurnitureEntry.StandingSign) entry.entry()).wallBlockId()))
                .addAction(FurnitureKeys.HANGING_SIGN, (context, entry) -> context.tag(BlockTags.WALL_HANGING_SIGNS).add(((FurnitureEntry.HangingSign) entry.entry()).wallBlockId()));
    }
}
