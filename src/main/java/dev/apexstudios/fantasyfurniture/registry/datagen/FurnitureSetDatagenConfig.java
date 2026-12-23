package dev.apexstudios.fantasyfurniture.registry.datagen;

import dev.apexstudios.fantasyfurniture.registry.FurnitureKey;
import dev.apexstudios.fantasyfurniture.registry.FurnitureSet;
import dev.apexstudios.fantasyfurniture.registry.datagen.datamap.FurnitureDataMapHandlers;
import dev.apexstudios.fantasyfurniture.registry.datagen.datamap.FurnitureDataMapProvider;
import dev.apexstudios.fantasyfurniture.registry.datagen.loot.FurnitureBlockLootProvider;
import dev.apexstudios.fantasyfurniture.registry.datagen.loot.FurnitureLootHandlers;
import dev.apexstudios.fantasyfurniture.registry.datagen.model.FurnitureModelHandlers;
import dev.apexstudios.fantasyfurniture.registry.datagen.model.FurnitureModelProvider;
import dev.apexstudios.fantasyfurniture.registry.datagen.tag.FurnitureBlockTagsProvider;
import dev.apexstudios.fantasyfurniture.registry.datagen.tag.FurnitureItemTagsProvider;
import dev.apexstudios.fantasyfurniture.registry.datagen.tag.FurnitureTagHandlers;
import dev.apexstudios.registree.api.Registree;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.Optionull;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.data.metadata.PackMetadataGenerator;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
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
    private final TagKey<Block> mineableTag;
    private final @Nullable ItemLike baseCraftingMaterial;

    private FurnitureSetDatagenConfig(Builder builder) {
        set = builder.set;
        displayName = format(builder.displayName, set.identifier());
        variantDisplayNames = Collections.unmodifiableMap(builder.variantDisplayNames);
        pieceNameOverrides = Collections.unmodifiableMap(builder.pieceNameOverrides);
        mineableTag = builder.mineableTag;
        baseCraftingMaterial = builder.baseCraftingMaterial;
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

    public TagKey<Block> mineableTag() {
        return mineableTag;
    }

    public Optional<ItemLike> baseCraftingMaterial() {
        return Optional.ofNullable(baseCraftingMaterial);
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

    public static void registerDefaultHandlers() {
        FurnitureModelHandlers.registerDefault();
        FurnitureLootHandlers.registerDefault();
        FurnitureTagHandlers.registerDefault();
        FurnitureDataMapHandlers.registerDefault();
    }

    public static final class Builder {
        private final FurnitureSet set;
        private @Nullable String displayName;
        private final Map<String, String> variantDisplayNames = new HashMap<>();
        private final Map<FurnitureKey<?>, String> pieceNameOverrides = new HashMap<>();
        private TagKey<Block> mineableTag = BlockTags.MINEABLE_WITH_AXE;
        private @Nullable ItemLike baseCraftingMaterial;

        private Builder(FurnitureSet set) {
            this.set = set;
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

        public Builder mineableTag(TagKey<Block> mineableTag) {
            this.mineableTag = mineableTag;
            return this;
        }

        public Builder baseCraftingMaterial(ItemLike baseCraftingMaterial) {
            this.baseCraftingMaterial = baseCraftingMaterial;
            return this;
        }

        public FurnitureSetDatagenConfig build() {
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
