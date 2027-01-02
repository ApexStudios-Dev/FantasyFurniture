package dev.apexstudios.fantasyfurniture.data;

import com.google.common.collect.Multimap;
import com.google.common.collect.MultimapBuilder;
import com.google.common.collect.Multimaps;
import dev.apexstudios.apexcore.api.data.BlockLootProvider;
import dev.apexstudios.fantasyfurniture.set.FurnitureEntry;
import dev.apexstudios.fantasyfurniture.set.FurnitureKey;
import dev.apexstudios.fantasyfurniture.set.FurnitureSet;
import dev.apexstudios.fantasyfurniture.set.FurnitureVariants;
import dev.apexstudios.registree.api.Registree;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.data.metadata.PackMetadataGenerator;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockItemTagId;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;
import net.neoforged.neoforge.registries.datamaps.builtin.Flammable;
import org.jspecify.annotations.Nullable;

public final class FurnitureDatagenTemplate {
    private final @Nullable String displayName;
    private final Map<FurnitureKey<?>, String> pieceNames;
    private final FurnitureDatagenHandler<FurnitureDatagenContext.Model> models;
    private final FurnitureDatagenHandler<FurnitureSetBlockLootProvider> lootTables;
    private final Set<BlockItemTagId> globalBlockItemTags;
    private final Set<TagKey<Block>> globalBlockTags;
    private final Set<TagKey<Item>> globalItemTags;
    private final Multimap<FurnitureKey<?>, BlockItemTagId> blockItemTags;
    private final Multimap<FurnitureKey<?>, TagKey<Block>> blockTags;
    private final Multimap<FurnitureKey<?>, TagKey<Item>> itemTags;
    private final @Nullable Flammable defaultFlammable;
    private final Map<FurnitureKey<?>, @Nullable Flammable> flammableOverrides;
    private final Multimap<FurnitureKey<?>, FurnitureDefinition.ParticleEmitter> particles;
    private final Multimap<FurnitureKey<?>, BlockPos> lightCells;
    private final PlacementRotation defaultPlacementRotation;
    private final Map<FurnitureKey<?>, PlacementRotation> placementRotationOverrides;

    private FurnitureDatagenTemplate(Builder builder) {
        this.displayName = builder.displayName;
        this.pieceNames = Collections.unmodifiableMap(new HashMap<>(builder.pieceNames));
        this.models = builder.models.build();
        this.lootTables = builder.lootTables.build();
        this.globalBlockItemTags = Collections.unmodifiableSet(new LinkedHashSet<>(builder.globalBlockItemTags));
        this.globalBlockTags = Collections.unmodifiableSet(new LinkedHashSet<>(builder.globalBlockTags));
        this.globalItemTags = Collections.unmodifiableSet(new LinkedHashSet<>(builder.globalItemTags));
        this.blockItemTags = Multimaps.unmodifiableMultimap(builder.blockItemTags);
        this.blockTags = Multimaps.unmodifiableMultimap(builder.blockTags);
        this.itemTags = Multimaps.unmodifiableMultimap(builder.itemTags);
        this.defaultFlammable = builder.defaultFlammable;
        this.flammableOverrides = Collections.unmodifiableMap(new HashMap<>(builder.flammableOverrides));
        this.particles = Multimaps.unmodifiableMultimap(builder.particles);
        this.lightCells = Multimaps.unmodifiableMultimap(builder.lightCells);
        this.defaultPlacementRotation = builder.defaultPlacementRotation;
        this.placementRotationOverrides = Collections.unmodifiableMap(new HashMap<>(builder.placementRotationOverrides));
    }

    public Builder derive() {
        return new Builder(this);
    }

    public void bake(Registree registree, FurnitureSet set) {
        bakeSets(registree, List.of(set), false);
    }

    public void bakeVariants(Registree registree, FurnitureVariants variants) {
        bakeSets(registree, variants.sets(), true);
    }

    private void bakeSets(Registree registree, Collection<FurnitureSet> sets, boolean isVariants) {
        var packName = Objects.requireNonNullElseGet(displayName, () -> formatName(registree.namespace()));

        registree.events().addListener(GatherDataEvent.Client.class, event -> {
            event.addProvider(output -> PackMetadataGenerator.forFeaturePack(output, Component.literal(packName + " Furniture Set resources")));

            if(isVariants) {
                event.addProvider(output -> new FurnitureVariantModelProvider(output, sets));
            }

            event.addProvider(output -> new FurnitureSetModelProvider(output, registree, sets, this));
            event.addProvider(output -> new FurnitureSetLangProvider(output, sets, displayName, this));
            event.addProvider((output, registries) -> new FurnitureSetBlockTagsProvider(output, registries, sets, this));
            event.addProvider((output, registries) -> new FurnitureSetItemTagsProvider(output, registries, sets, this));
            event.addProvider((output, registries) -> new FurnitureSetDataMapProvider(output, registries, sets, this));
        });

        registree.events().addListener(GatherDataRegistryEntriesEvent.class, event -> event
                .lootTable(BlockLootProvider.create(context -> new FurnitureSetBlockLootProvider(context, registree, sets, this)))
        );
    }

    String pieceDisplayName(FurnitureKey<?> key) {
        return pieceNames.getOrDefault(key, formatName(key.name()));
    }

    <TEntry extends FurnitureEntry> void runModel(FurnitureDatagenContext.Model context, FurnitureKey<TEntry> key, TEntry entry) {
        models.run(context, key, entry);
    }

    <TEntry extends FurnitureEntry> void runLoot(FurnitureSetBlockLootProvider provider, FurnitureKey<TEntry> key, TEntry entry) {
        lootTables.run(provider, key, entry);
    }

    Iterable<BlockItemTagId> blockItemTagsFor(FurnitureKey<?> key) {
        var result = new LinkedHashSet<>(globalBlockItemTags);
        result.addAll(blockItemTags.get(key));
        return result;
    }

    Iterable<TagKey<Block>> blockTagsFor(FurnitureKey<?> key) {
        var result = new LinkedHashSet<>(globalBlockTags);
        result.addAll(blockTags.get(key));
        return result;
    }

    Iterable<TagKey<Item>> itemTagsFor(FurnitureKey<?> key) {
        var result = new LinkedHashSet<>(globalItemTags);
        result.addAll(itemTags.get(key));
        return result;
    }

    @Nullable Flammable flammableFor(FurnitureKey<?> key) {
        return flammableOverrides.containsKey(key) ? flammableOverrides.get(key) : defaultFlammable;
    }

    List<FurnitureDefinition.ParticleEmitter> particlesFor(FurnitureKey<?> key) {
        return List.copyOf(particles.get(key));
    }

    List<BlockPos> lightCellsFor(FurnitureKey<?> key) {
        return List.copyOf(lightCells.get(key));
    }

    PlacementRotation placementRotationFor(FurnitureKey<?> key) {
        return placementRotationOverrides.getOrDefault(key, defaultPlacementRotation);
    }

    public static Builder builder() {
        return new Builder();
    }

    static String formatName(String raw) {
        var parts = raw.split("_");
        var sb = new StringBuilder();

        for(var part : parts) {
            if(!part.isEmpty()) {
                if(!sb.isEmpty()) {
                    sb.append(' ');
                }

                sb.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
            }
        }

        return sb.toString();
    }

    public static final class Builder {
        private @Nullable String displayName;
        private final Map<FurnitureKey<?>, String> pieceNames = new HashMap<>();
        private final FurnitureDatagenHandler.Builder<FurnitureDatagenContext.Model> models;
        private final FurnitureDatagenHandler.Builder<FurnitureSetBlockLootProvider> lootTables;
        private final Set<BlockItemTagId> globalBlockItemTags = new LinkedHashSet<>();
        private final Set<TagKey<Block>> globalBlockTags = new LinkedHashSet<>();
        private final Set<TagKey<Item>> globalItemTags = new LinkedHashSet<>();
        private final Multimap<FurnitureKey<?>, BlockItemTagId> blockItemTags = MultimapBuilder.hashKeys().linkedHashSetValues().build();
        private final Multimap<FurnitureKey<?>, TagKey<Block>> blockTags = MultimapBuilder.hashKeys().linkedHashSetValues().build();
        private final Multimap<FurnitureKey<?>, TagKey<Item>> itemTags = MultimapBuilder.hashKeys().linkedHashSetValues().build();
        private @Nullable Flammable defaultFlammable;
        private final Map<FurnitureKey<?>, @Nullable Flammable> flammableOverrides = new HashMap<>();
        private final Multimap<FurnitureKey<?>, FurnitureDefinition.ParticleEmitter> particles = MultimapBuilder.hashKeys().arrayListValues().build();
        private final Multimap<FurnitureKey<?>, BlockPos> lightCells = MultimapBuilder.hashKeys().linkedHashSetValues().build();
        private PlacementRotation defaultPlacementRotation = PlacementRotation.HORIZONTAL_OPPOSITE;
        private final Map<FurnitureKey<?>, PlacementRotation> placementRotationOverrides = new HashMap<>();

        private Builder() {
            models = new FurnitureDatagenHandler.Builder<>();
            lootTables = new FurnitureDatagenHandler.Builder<>();
        }

        private Builder(FurnitureDatagenTemplate parent) {
            displayName = parent.displayName;
            pieceNames.putAll(parent.pieceNames);
            models = new FurnitureDatagenHandler.Builder<>(parent.models);
            lootTables = new FurnitureDatagenHandler.Builder<>(parent.lootTables);
            globalBlockItemTags.addAll(parent.globalBlockItemTags);
            globalBlockTags.addAll(parent.globalBlockTags);
            globalItemTags.addAll(parent.globalItemTags);
            blockItemTags.putAll(parent.blockItemTags);
            blockTags.putAll(parent.blockTags);
            itemTags.putAll(parent.itemTags);
            defaultFlammable = parent.defaultFlammable;
            flammableOverrides.putAll(parent.flammableOverrides);
            particles.putAll(parent.particles);
            lightCells.putAll(parent.lightCells);
            defaultPlacementRotation = parent.defaultPlacementRotation;
            placementRotationOverrides.putAll(parent.placementRotationOverrides);
        }

        public Builder displayName(String displayName) {
            this.displayName = displayName;
            return this;
        }

        public Builder pieceName(FurnitureKey<?> key, String name) {
            pieceNames.put(key, name);
            return this;
        }

        public Builder withTemplate(FurnitureDatagenTemplate other) {
            pieceNames.putAll(other.pieceNames);
            models.merge(other.models);
            lootTables.merge(other.lootTables);
            globalBlockItemTags.addAll(other.globalBlockItemTags);
            globalBlockTags.addAll(other.globalBlockTags);
            globalItemTags.addAll(other.globalItemTags);
            blockItemTags.putAll(other.blockItemTags);
            blockTags.putAll(other.blockTags);
            itemTags.putAll(other.itemTags);
            flammableOverrides.putAll(other.flammableOverrides);
            particles.putAll(other.particles);
            lightCells.putAll(other.lightCells);
            placementRotationOverrides.putAll(other.placementRotationOverrides);
            return this;
        }

        public Builder defaultModel(FurnitureDatagenContext.@Nullable Action<FurnitureDatagenContext.Model, FurnitureEntry> action) {
            models.defaultAction(action);
            return this;
        }

        public <TEntry extends FurnitureEntry> Builder overrideModel(FurnitureKey<TEntry> key, FurnitureDatagenContext.@Nullable Action<FurnitureDatagenContext.Model, TEntry> action) {
            models.override(key, action);
            return this;
        }

        public Builder defaultLoot(FurnitureDatagenContext.@Nullable Action<FurnitureSetBlockLootProvider, FurnitureEntry> action) {
            lootTables.defaultAction(action);
            return this;
        }

        public <TEntry extends FurnitureEntry> Builder overrideLoot(FurnitureKey<TEntry> key, FurnitureDatagenContext.@Nullable Action<FurnitureSetBlockLootProvider, TEntry> action) {
            lootTables.override(key, action);
            return this;
        }

        public Builder addGlobalBlockItemTag(BlockItemTagId... tags) {
            Collections.addAll(globalBlockItemTags, tags);
            return this;
        }

        public Builder clearGlobalBlockItemTags() {
            globalBlockItemTags.clear();
            return this;
        }

        @SafeVarargs
        public final Builder addGlobalBlockTag(TagKey<Block>... tags) {
            Collections.addAll(globalBlockTags, tags);
            return this;
        }

        public Builder clearGlobalBlockTags() {
            globalBlockTags.clear();
            return this;
        }

        @SafeVarargs
        public final Builder addGlobalItemTag(TagKey<Item>... tags) {
            Collections.addAll(globalItemTags, tags);
            return this;
        }

        public Builder clearGlobalItemTags() {
            globalItemTags.clear();
            return this;
        }

        public Builder addBlockItemTag(FurnitureKey<?> key, BlockItemTagId... tags) {
            for(var tag : tags) {
                blockItemTags.put(key, tag);
            }

            return this;
        }

        public Builder clearBlockItemTags(FurnitureKey<?> key) {
            blockItemTags.removeAll(key);
            return this;
        }

        public Builder replaceBlockItemTag(FurnitureKey<?> key, BlockItemTagId... tags) {
            return clearBlockItemTags(key).addBlockItemTag(key, tags);
        }

        @SafeVarargs
        public final Builder addBlockTag(FurnitureKey<?> key, TagKey<Block>... tags) {
            for(var tag : tags) {
                blockTags.put(key, tag);
            }

            return this;
        }

        public Builder clearBlockTags(FurnitureKey<?> key) {
            blockTags.removeAll(key);
            return this;
        }

        @SafeVarargs
        public final Builder replaceBlockTag(FurnitureKey<?> key, TagKey<Block>... tags) {
            return clearBlockTags(key).addBlockTag(key, tags);
        }

        @SafeVarargs
        public final Builder addItemTag(FurnitureKey<?> key, TagKey<Item>... tags) {
            for(var tag : tags) {
                itemTags.put(key, tag);
            }

            return this;
        }

        public Builder clearItemTags(FurnitureKey<?> key) {
            itemTags.removeAll(key);
            return this;
        }

        @SafeVarargs
        public final Builder replaceItemTag(FurnitureKey<?> key, TagKey<Item>... tags) {
            return clearItemTags(key).addItemTag(key, tags);
        }

        public Builder defaultFlammable(@Nullable Flammable flammable) {
            this.defaultFlammable = flammable;
            return this;
        }

        public Builder overrideFlammable(FurnitureKey<?> key, @Nullable Flammable flammable) {
            this.flammableOverrides.put(key, flammable);
            return this;
        }

        public Builder addParticle(FurnitureKey<?> key, FurnitureDefinition.ParticleEmitter... emitters) {
            for(var emitter : emitters) {
                particles.put(key, emitter);
            }
            return this;
        }

        public Builder clearParticles(FurnitureKey<?> key) {
            particles.removeAll(key);
            return this;
        }

        public Builder addLightCell(FurnitureKey<?> key, BlockPos... cells) {
            for(var cell : cells) {
                lightCells.put(key, cell.immutable());
            }
            return this;
        }

        public Builder clearLightCells(FurnitureKey<?> key) {
            lightCells.removeAll(key);
            return this;
        }

        public Builder defaultPlacementRotation(PlacementRotation rotation) {
            this.defaultPlacementRotation = rotation;
            return this;
        }

        public Builder overridePlacementRotation(FurnitureKey<?> key, PlacementRotation rotation) {
            this.placementRotationOverrides.put(key, rotation);
            return this;
        }

        public FurnitureDatagenTemplate build() {
            return new FurnitureDatagenTemplate(this);
        }
    }
}
