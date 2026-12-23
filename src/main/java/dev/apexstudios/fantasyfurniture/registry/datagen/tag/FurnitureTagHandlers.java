package dev.apexstudios.fantasyfurniture.registry.datagen.tag;

import dev.apexstudios.fantasyfurniture.block.IFurnitureBlock;
import dev.apexstudios.fantasyfurniture.registry.FurnitureEntry;
import dev.apexstudios.fantasyfurniture.registry.FurnitureKey;
import dev.apexstudios.fantasyfurniture.registry.FurnitureKeys;
import dev.apexstudios.fantasyfurniture.registry.datagen.FurnitureSetDatagenConfig;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.tags.BlockItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockItemTagId;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

public final class FurnitureTagHandlers {
    public static final TagHandler<Block> BLOCK = new TagHandler<>(FurnitureEntry::blockId);
    public static final TagHandler<Item> ITEM = new TagHandler<>(FurnitureEntry::itemId);

    private static final Map<FurnitureKey<?>, List<BlockItemTagId>> BLOCK_ITEM_TAGS = new ConcurrentHashMap<>();
    private static final Map<FurnitureKey<?>, FurnitureBlockItemTagHandler<?>> BLOCK_ITEM_HANDLER = new ConcurrentHashMap<>();

    public static void registerBlockItemTags(FurnitureKey<?> key, BlockItemTagId... tags) {
        var blockItemTags = BLOCK_ITEM_TAGS.computeIfAbsent(key, _ -> new ArrayList<>());
        Collections.addAll(blockItemTags, tags);
    }

    public static <TBlock extends Block & IFurnitureBlock> void registerBlockItemTagHandler(FurnitureKey<TBlock> key, FurnitureBlockItemTagHandler<TBlock> handler) {
        BLOCK_ITEM_HANDLER.put(key, handler);
    }

    public static void generateBlockItems(
            FurnitureSetDatagenConfig config,
            Function<BlockItemTagId, BlockItemTagsProvider.CombinedAppender> tagGetter
    ) {
        config.set().forEachWithColor((color, entry) -> generateBlockItems(color, entry, tagGetter));
    }

    private static <TBlock extends Block & IFurnitureBlock> void generateBlockItems(
            @Nullable DyeColor color,
            FurnitureEntry<TBlock> entry,
            Function<BlockItemTagId, BlockItemTagsProvider.CombinedAppender> tagGetter
    ) {
        var key = entry.key();
        var tags = BLOCK_ITEM_TAGS.get(key);

        if(tags != null && !tags.isEmpty()) {
            var blockItemId = entry.blockItemId();

            for(var tag : tags) {
                tagGetter.apply(tag).add(blockItemId);
            }
        }

        var handler = BLOCK_ITEM_HANDLER.get(key);

        if(handler != null) {
            ((FurnitureBlockItemTagHandler<TBlock>) handler).generate(color, entry, tagGetter);
        }
    }

    @ApiStatus.Internal
    public static void registerDefault() {
        registerBlockItemTags(FurnitureKeys.PLANKS, BlockItemTags.PLANKS);
        registerBlockItemTags(FurnitureKeys.STAIRS, BlockItemTags.WOODEN_STAIRS);
        registerBlockItemTags(FurnitureKeys.SLAB, BlockItemTags.WOODEN_SLABS);
        registerBlockItemTags(FurnitureKeys.FENCE, BlockItemTags.WOODEN_FENCES);
        registerBlockItemTags(FurnitureKeys.FENCE_GATE, BlockItemTags.FENCE_GATES);
        registerBlockItemTags(FurnitureKeys.TRAPDOOR, BlockItemTags.WOODEN_TRAPDOORS);
        registerBlockItemTags(FurnitureKeys.PRESSURE_PLATE, BlockItemTags.WOODEN_PRESSURE_PLATES);
        registerBlockItemTags(FurnitureKeys.SIGN, BlockItemTags.SIGNS);
        registerBlockItemTags(FurnitureKeys.HANGING_SIGN, BlockItemTags.HANGING_SIGNS);
        registerBlockItemTags(FurnitureKeys.WOOL, BlockItemTags.WOOL);
        registerBlockItemTags(FurnitureKeys.CARPET, BlockItemTags.WOOL_CARPETS);
        registerBlockItemTags(FurnitureKeys.BED_SINGLE, BlockItemTags.BEDS);
        registerBlockItemTags(FurnitureKeys.BED_DOUBLE, BlockItemTags.BEDS);

        BLOCK.registerCustom(FurnitureKeys.SIGN, (provider, _, _, entry) -> provider
                .getOrCreateRawBuilder(BlockTags.WALL_SIGNS)
                .addElement(((FurnitureEntry.StandingSign) entry).wallBlockId().identifier())
        );

        BLOCK.registerCustom(FurnitureKeys.HANGING_SIGN, (provider, _, _, entry) -> provider
                .getOrCreateRawBuilder(BlockTags.WALL_HANGING_SIGNS)
                .addElement(((FurnitureEntry.HangingSign) entry).wallBlockId().identifier())
        );
    }

    public static final class TagHandler<TRegistry> {
        private final Map<FurnitureKey<?>, List<TagKey<TRegistry>>> tags = new ConcurrentHashMap<>();
        private final Map<FurnitureKey<?>, FurnitureTagHandler<TRegistry, ?>> handlers = new ConcurrentHashMap<>();
        private final Function<FurnitureEntry<?>, ResourceKey<TRegistry>> keyGetter;

        public TagHandler(Function<FurnitureEntry<?>, ResourceKey<TRegistry>> keyGetter) {
            this.keyGetter = keyGetter;
        }

        public <TBlock extends Block & IFurnitureBlock> void registerTags(FurnitureKey<TBlock> key, TagKey<TRegistry>... tags) {
            var tagList = this.tags.computeIfAbsent(key, _ -> new LinkedList<>());
            Collections.addAll(tagList, tags);
        }

        public <TBlock extends Block & IFurnitureBlock> void registerCustom(FurnitureKey<TBlock> key, FurnitureTagHandler<TRegistry, TBlock> handler) {
            handlers.put(key, handler);
        }

        public void generate(
                TagsProvider<TRegistry> provider,
                HolderLookup.Provider registries,
                FurnitureSetDatagenConfig config
        ) {
            config.set().forEachWithColor((color, entry) -> generate(
                    provider,
                    registries,
                    color,
                    entry
            ));
        }

        @SuppressWarnings("unchecked")
        private <TBlock extends Block & IFurnitureBlock> void generate(
                TagsProvider<TRegistry> provider,
                HolderLookup.Provider registries,
                @Nullable DyeColor color,
                FurnitureEntry<TBlock> entry
        ) {
            var key = entry.key();
            var tags = this.tags.get(key);

            if(tags != null && !tags.isEmpty()) {
                var identifier = keyGetter.apply(entry).identifier();

                for(var tag : tags) {
                    provider.getOrCreateRawBuilder(tag).addElement(identifier);
                }
            }

            var handler = handlers.get(key);

            if(handler != null) {
                ((FurnitureTagHandler<TRegistry, TBlock>) handler).generate(
                        provider,
                        registries,
                        color,
                        entry
                );
            }
        }
    }
}
