package dev.apexstudios.fantasyfurniture.registry.datagen;

import dev.apexstudios.fantasyfurniture.registry.FurnitureKey;
import dev.apexstudios.fantasyfurniture.registry.FurnitureSet;
import dev.apexstudios.fantasyfurniture.registry.datagen.datamap.FurnitureDataMapProvider;
import dev.apexstudios.fantasyfurniture.registry.datagen.datamap.FurnitureDataMapProviderContext;
import dev.apexstudios.fantasyfurniture.registry.datagen.datamap.FurnitureDataMaps;
import dev.apexstudios.fantasyfurniture.registry.datagen.loot.FurnitureBlockLootProvider;
import dev.apexstudios.fantasyfurniture.registry.datagen.loot.FurnitureBlockLootTables;
import dev.apexstudios.fantasyfurniture.registry.datagen.model.FurnitureModelProvider;
import dev.apexstudios.fantasyfurniture.registry.datagen.model.FurnitureModels;
import dev.apexstudios.fantasyfurniture.registry.datagen.model.ModelProviderContext;
import dev.apexstudios.fantasyfurniture.registry.datagen.tag.FurnitureBlockItemTagProviderContext;
import dev.apexstudios.fantasyfurniture.registry.datagen.tag.FurnitureBlockTagsProvider;
import dev.apexstudios.fantasyfurniture.registry.datagen.tag.FurnitureItemTagsProvider;
import dev.apexstudios.fantasyfurniture.registry.datagen.tag.FurnitureTagProviderContext;
import dev.apexstudios.fantasyfurniture.registry.datagen.tag.FurnitureTags;
import dev.apexstudios.registree.api.Registree;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.Optionull;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.data.metadata.PackMetadataGenerator;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockItemTagId;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;
import org.apache.commons.lang3.text.WordUtils;
import org.jspecify.annotations.Nullable;

public final class FurnitureSetDatagenConfig {
    private final FurnitureSet set;
    private final String displayName;
    private final Map<String, String> variantDisplayNames;
    private final Map<FurnitureKey<?>, String> pieceNameOverrides;
    private final @Nullable ItemLike baseCraftingMaterial;
    private final FurnitureDatagenHandler<ModelProviderContext> models;
    private final FurnitureDatagenHandler<FurnitureDataMapProviderContext> dataMaps;
    private final FurnitureDatagenHandler<FurnitureBlockLootProvider> lootTables;
    private final FurnitureDatagenTracker<FurnitureBlockItemTagProviderContext, BlockItemTagId> blockItemTags;
    private final FurnitureDatagenTracker<FurnitureTagProviderContext<Block>, TagKey<Block>> blockTags;
    private final FurnitureDatagenTracker<FurnitureTagProviderContext<Item>, TagKey<Item>> itemTags;

    private FurnitureSetDatagenConfig(Builder builder) {
        set = builder.set;
        displayName = format(builder.displayName, set.identifier());
        variantDisplayNames = Map.copyOf(builder.variantDisplayNames);
        pieceNameOverrides = Map.copyOf(builder.pieceNameOverrides);
        baseCraftingMaterial = builder.baseCraftingMaterial;
        models = builder.models.build();
        dataMaps = builder.dataMaps.build();
        lootTables = builder.lootTables.build();
        blockItemTags = builder.blockItemTags.build();
        blockTags = builder.blockTags.build();
        itemTags = builder.itemTags.build();
    }

    public FurnitureSet set() {
        return set;
    }

    public String displayName() {
        return displayName;
    }

    public String variantDisplayName(String variant) {
        return format(variantDisplayNames.get(variant), variant);
    }

    public String pieceDisplayName(FurnitureKey<?> key) {
        return format(pieceNameOverrides.get(key), key.name());
    }

    public Optional<ItemLike> baseCraftingMaterial() {
        return Optional.ofNullable(baseCraftingMaterial);
    }

    public void generateModels(ModelProviderContext context) {
        models.generate(context, this);
    }

    public void generateDataMaps(FurnitureDataMapProviderContext context) {
        dataMaps.generate(context, this);
    }

    public void generateLooTables(FurnitureBlockLootProvider context) {
        lootTables.generate(context, this);
    }

    public void generateBlockItemTags(FurnitureBlockItemTagProviderContext context) {
        blockItemTags.generate(context, this);
    }

    public void generateBlockTags(FurnitureTagProviderContext<Block> context) {
        blockTags.generate(context, this);
    }

    public void generateItemTags(FurnitureTagProviderContext<Item> context) {
        itemTags.generate(context, this);
    }

    public static Builder builder(FurnitureSet set) {
        return new Builder(set);
    }

    public static String formatIdentifier(String raw) {
        return WordUtils.capitalizeFully(raw.replace('_', ' '));
    }

    private static String format(@Nullable String displayName, String raw) {
        return Optionull.mapOrElse(displayName, FurnitureSetDatagenConfig::formatIdentifier, () -> formatIdentifier(raw));
    }

    public static final class Builder {
        private final FurnitureSet set;
        private @Nullable String displayName;
        private final Map<String, String> variantDisplayNames = new HashMap<>();
        private final Map<FurnitureKey<?>, String> pieceNameOverrides = new HashMap<>();
        private @Nullable TagKey<Block> mineableTag = BlockTags.MINEABLE_WITH_AXE;
        private @Nullable ItemLike baseCraftingMaterial;
        private final FurnitureDatagenHandler.Builder<ModelProviderContext, ?> models = new FurnitureDatagenHandler.Builder<>();
        private final FurnitureDatagenHandler.Builder<FurnitureDataMapProviderContext, ?> dataMaps = new FurnitureDatagenHandler.Builder<>();
        private final FurnitureDatagenHandler.Builder<FurnitureBlockLootProvider, ?> lootTables = new FurnitureDatagenHandler.Builder<>();
        private final FurnitureDatagenTracker.Builder<FurnitureBlockItemTagProviderContext, BlockItemTagId> blockItemTags = new FurnitureDatagenTracker.Builder<>((context, tagId, entry) -> context.tag(tagId).add(entry.entry().blockItemId()));
        private final FurnitureDatagenTracker.Builder<FurnitureTagProviderContext<Block>, TagKey<Block>> blockTags = new FurnitureDatagenTracker.Builder<>((context, tag, entry) -> context.tag(tag).add(entry.entry().blockId()));
        private final FurnitureDatagenTracker.Builder<FurnitureTagProviderContext<Item>, TagKey<Item>> itemTags = new FurnitureDatagenTracker.Builder<>((context, tag, entry) -> context.tag(tag).add(entry.entry().itemId()));

        private Builder(FurnitureSet set) {
            this.set = set;

            FurnitureModels.registerDefaults(models);
            FurnitureTags.registerDefaults(blockItemTags);
            FurnitureTags.registerBlockDefaults(blockTags);
            FurnitureDataMaps.registerDefaults(dataMaps);
            FurnitureBlockLootTables.registerDefaults(lootTables);
        }

        public Builder displayName(String displayName) {
            this.displayName = displayName;
            return this;
        }

        public Builder variantDisplayName(String variant, String displayName) {
            variantDisplayNames.put(variant, displayName);
            return this;
        }

        public Builder pieceName(FurnitureKey<?> key, String displayName) {
            pieceNameOverrides.put(key, displayName);
            return this;
        }

        public Builder mineableTag(@Nullable TagKey<Block> mineableTag) {
            this.mineableTag = mineableTag;
            return this;
        }

        public Builder baseCraftingMaterial(ItemLike baseCraftingMaterial) {
            this.baseCraftingMaterial = baseCraftingMaterial;
            return this;
        }

        public Builder models(Consumer<FurnitureDatagenHandler.Builder<ModelProviderContext, ?>> action) {
            action.accept(models);
            return this;
        }

        public Builder dataMaps(Consumer<FurnitureDatagenHandler.Builder<FurnitureDataMapProviderContext, ?>> action) {
            action.accept(dataMaps);
            return this;
        }

        public Builder lootTables(Consumer<FurnitureDatagenHandler.Builder<FurnitureBlockLootProvider, ?>> action) {
            action.accept(lootTables);
            return this;
        }

        public Builder blockItemTags(Consumer<FurnitureDatagenTracker.Builder<FurnitureBlockItemTagProviderContext, BlockItemTagId>> action) {
            action.accept(blockItemTags);
            return this;
        }

        public Builder blockTags(Consumer<FurnitureDatagenTracker.Builder<FurnitureTagProviderContext<Block>, TagKey<Block>>> action) {
            action.accept(blockTags);
            return this;
        }

        public Builder itemTags(Consumer<FurnitureDatagenTracker.Builder<FurnitureTagProviderContext<Item>, TagKey<Item>>> action) {
            action.accept(itemTags);
            return this;
        }

        public FurnitureSetDatagenConfig build() {
            if(mineableTag != null) {
                blockTags.addGlobal(mineableTag);
            }

            return new FurnitureSetDatagenConfig(this);
        }

        public void build(Registree registree) {
            buildDefaults(build(), registree);
        }

        private static void buildDefaults(FurnitureSetDatagenConfig config, Registree registree) {
            var events = registree.events();

            events.addListener(GatherDataEvent.Client.class, event -> {
                event.addProvider(output -> PackMetadataGenerator.forFeaturePack(output, Component.literal(config.displayName + " Furniture Set resources")));

                event.addProvider(output -> new FurnitureModelProvider(output, config, registree));
                event.addProvider(output -> new FurnitureLangProvider(output, config));
                event.addProvider((output, registries) -> new FurnitureBlockTagsProvider(output, config, registries));
                event.addProvider((output, registries) -> new FurnitureItemTagsProvider(output, config, registries));
                event.addProvider((output, registries) -> new FurnitureDataMapProvider(output, config, registries));
            });

            events.addListener(GatherDataRegistryEntriesEvent.class, event -> {
                event.lootTable(new LootTableProvider.SubProviderEntry(context -> new FurnitureBlockLootProvider(context, config, registree), LootContextParamSets.BLOCK));
            });
        }
    }
}
