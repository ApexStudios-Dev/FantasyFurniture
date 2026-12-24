package dev.apexstudios.fantasyfurniture.registry;

import com.mojang.datafixers.util.Either;
import dev.apexstudios.fantasyfurniture.block.IFurnitureBlock;
import dev.apexstudios.fantasyfurniture.registry.dye.DyeScheme;
import dev.apexstudios.fantasyfurniture.registry.dye.DyeableFurniture;
import dev.apexstudios.fantasyfurniture.util.GenericGroup;
import dev.apexstudios.registree.api.Registree;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.Optionull;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Group;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.jspecify.annotations.Nullable;

public final class FurnitureSet implements Group<FurnitureBlockCollection> {
    private static final Map<String, FurnitureSet> SETS = new LinkedHashMap<>();

    private final String identifier;
    private final FurnitureBlockCollection blocks;
    private final Map<String, FurnitureBlockCollection> variants;

    private FurnitureSet(String identifier, FurnitureBlockCollection blocks, Map<String, FurnitureBlockCollection> variants) {
        this.identifier = identifier;
        this.blocks = blocks;
        this.variants = Collections.unmodifiableMap(variants);

        SETS.put(identifier, this);
    }

    public String identifier() {
        return identifier;
    }

    public Set<String> variants() {
        return variants.keySet();
    }

    public Set<Map.Entry<String, FurnitureBlockCollection>> variantSet() {
        return variants.entrySet();
    }

    public FurnitureBlockCollection blocks() {
        return blocks;
    }

    public Optional<FurnitureBlockCollection> variant(String variant) {
        return Optional.ofNullable(variants.get(variant));
    }

    public void forEachWithColor(BiConsumer<@Nullable DyeColor, FurnitureEntry<?>> action) {
        forEach(blocks -> blocks.forEachWithColor(action));
    }

    @Override
    public List<FurnitureBlockCollection> asList() {
        var result = new ArrayList<FurnitureBlockCollection>(variants.size() + 1);
        forEach(result::add);
        return result;
    }

    @Override
    public void forEach(Consumer<FurnitureBlockCollection> consumer) {
        consumer.accept(blocks);
        variants.values().forEach(consumer);
    }

    @Override
    public <U> Group<U> map(Function<FurnitureBlockCollection, U> mapper) {
        var stream = Stream.<FurnitureBlockCollection>builder();
        forEach(stream);
        return new GenericGroup<>(stream.build().map(mapper).toList());
    }

    public static Builder builder(String identifier) {
        return new Builder(identifier);
    }

    public static Collection<FurnitureSet> allSets() {
        return Collections.unmodifiableCollection(SETS.values());
    }

    public static Block[] collectAllBlocks(FurnitureKey<?>... keys) {
        return FurnitureBlockAttachments.collectAllBlocks(keys);
    }

    public static final class Builder {
        private final String identifier;
        private final List<FurnitureBundle.Spec<?>> specs = new LinkedList<>();
        private final Set<FurnitureKey<?>> excludedKeys = new LinkedHashSet<>();
        private final Set<String> variants = new LinkedHashSet<>();
        private final Map<String, Function<BlockBehaviour.Properties, BlockBehaviour.Properties>> variantBlockProperties = new HashMap<>();
        private final Map<String, Function<Item.Properties, Item.Properties>> variantItemProperties = new HashMap<>();
        private final Map<FurnitureKey<?>, Function<BlockBehaviour.Properties, BlockBehaviour.Properties>> pieceBlockProperties = new HashMap<>();
        private final Map<FurnitureKey<?>, Function<Item.Properties, Item.Properties>> pieceItemProperties = new HashMap<>();
        private final Map<FurnitureKey<?>, @Nullable DyeScheme> pieceDyeSchemeOverride = new HashMap<>();
        private FurnitureKey<?> creativeModeTabIcon = FurnitureKeys.WOOL;

        private boolean prefixId = false;
        private @Nullable DyeScheme dyeScheme = null;
        private Function<BlockBehaviour.Properties, BlockBehaviour.Properties> baseBlockProperties = Function.identity();
        private Function<Item.Properties, Item.Properties> baseItemProperties = Function.identity();

        private Builder(String identifier) {
            this.identifier = identifier;
        }

        public Builder withDyeScheme(@Nullable DyeScheme dyeScheme) {
            this.dyeScheme = dyeScheme;
            return this;
        }

        public Builder overrideDyeScheme(FurnitureKey<?> key, @Nullable DyeScheme dyeScheme) {
            pieceDyeSchemeOverride.put(key, dyeScheme);
            return this;
        }

        public Builder creativeModeTabIcon(FurnitureKey<?> creativeModeTabIcon) {
            this.creativeModeTabIcon = creativeModeTabIcon;
            return this;
        }

        public Builder prefixId(boolean prefixId) {
            this.prefixId = prefixId;
            return this;
        }

        public Builder baseBlockProperties(Function<BlockBehaviour.Properties, BlockBehaviour.Properties> baseBlockProperties) {
            this.baseBlockProperties = baseBlockProperties;
            return this;
        }

        public Builder baseItemProperties(Function<Item.Properties, Item.Properties> baseItemProperties) {
            this.baseItemProperties = baseItemProperties;
            return this;
        }

        public Builder withVariant(String... variants) {
            Collections.addAll(this.variants, variants);
            return this;
        }

        public Builder variantBlockProperties(String variant, Function<BlockBehaviour.Properties, BlockBehaviour.Properties> blockProperties) {
            variantBlockProperties.put(variant, blockProperties);
            return this;
        }

        public Builder variantItemProperties(String variant, Function<Item.Properties, Item.Properties> itemProperties) {
            variantItemProperties.put(variant, itemProperties);
            return this;
        }

        public Builder withBundle(FurnitureBundle bundle) {
            specs.addAll(bundle.specs());
            return this;
        }

        public <TBlock extends Block & IFurnitureBlock> Builder withSpec(
                FurnitureKey<TBlock> key,
                FurnitureType<TBlock> type,
                Function<BlockBehaviour.Properties, BlockBehaviour.Properties> blockProperties,
                Function<Item.Properties, Item.Properties> itemProperties
        ) {
            specs.add(new FurnitureBundle.Spec<>(key, type, blockProperties, itemProperties));
            return this;
        }

        public <TBlock extends Block & IFurnitureBlock> Builder withSpec(
                FurnitureKey<TBlock> key,
                FurnitureType<TBlock> type,
                Function<BlockBehaviour.Properties, BlockBehaviour.Properties> blockProperties
        ) {
            return withSpec(key, type, blockProperties, Function.identity());
        }

        public <TBlock extends Block & IFurnitureBlock> Builder withSpec(FurnitureKey<TBlock> key, FurnitureType<TBlock> type) {
            return withSpec(key, type, Function.identity());
        }

        public Builder without(FurnitureKey<?>... keys) {
            Collections.addAll(excludedKeys, keys);
            return this;
        }

        public Builder overrideBlockProperties(FurnitureKey<?> key, Function<BlockBehaviour.Properties, BlockBehaviour.Properties> blockProperties) {
            pieceBlockProperties.put(key, blockProperties);
            return this;
        }

        public Builder overrideItemProperties(FurnitureKey<?> key, Function<Item.Properties, Item.Properties> itemProperties) {
            pieceItemProperties.put(key, itemProperties);
            return this;
        }

        public FurnitureSet build(Registree registree) {
            var blocks = registerVariant(registree, null);

            if(!variants.isEmpty()) {
                var variants = new LinkedHashMap<String, FurnitureBlockCollection>();

                for(var variant : this.variants) {
                    variants.put(variant, registerVariant(registree, variant));
                }

                return new FurnitureSet(identifier, blocks, variants);
            }

            return new FurnitureSet(identifier, blocks, Map.of());
        }

        private String registryName(@Nullable String variant, String suffix) {
            var partName = variant == null ? suffix : variant + '_' + suffix;
            return prefixId ? identifier + '_' + partName : partName;
        }

        private FurnitureBlockCollection registerVariant(
                Registree registree,
                @Nullable String variant
        ) {
            var entries = new LinkedHashMap<FurnitureKey<?>, Either<? extends FurnitureEntry<?>, ? extends DyeableFurniture<?>>>();

            var context = new FurnitureRegistrationContext() {
                private @Nullable FurnitureBlockCollection blocks = null;

                @Override
                public String identifier() {
                    return identifier;
                }

                @Override
                public String resolveName(String suffix) {
                    return registryName(variant, suffix);
                }

                @SuppressWarnings("unchecked")
                @Override
                public <TBlock extends Block & IFurnitureBlock> Optional<FurnitureEntry<TBlock>> get(FurnitureKey<TBlock> key) {
                    var entry = (Either<FurnitureEntry<TBlock>, DyeableFurniture<TBlock>>) entries.get(key);

                    if(entry == null) {
                        return Optional.empty();
                    }

                    return Optional.of(entry.map(Function.identity(), DyeableFurniture::getDefault));
                }

                @Override
                public void registerAuxiliary(FurnitureKey<?> key, Supplier<? extends Block> additional) {
                    FurnitureBlockAttachments.attachBlock(key, additional);
                }

                @Override
                public FurnitureBlockCollection getBlockCollection() {
                    return Objects.requireNonNull(blocks);
                }
            };

            var variantBlockProperties = Optionull.mapOrDefault(variant, v -> this.variantBlockProperties.getOrDefault(v, Function.identity()), Function.<BlockBehaviour.Properties>identity());
            var variantItemProperties = Optionull.mapOrDefault(variant, v -> this.variantItemProperties.getOrDefault(v, Function.identity()), Function.<Item.Properties>identity());

            for(var spec : specs) {
                if(excludedKeys.contains(spec.key())) {
                    continue;
                }

                var entry = registerSpec(
                        registree,
                        context,
                        variantBlockProperties,
                        variantItemProperties,
                        spec
                );

                entries.put(spec.key(), entry);
            }

            context.blocks = new FurnitureBlockCollection(
                    registree,
                    registryName(variant, "items"),
                    creativeModeTabIcon,
                    entries
            );

            return context.blocks;
        }

        private <TBlock extends Block & IFurnitureBlock> Either<FurnitureEntry<TBlock>, DyeableFurniture<TBlock>> registerSpec(
                Registree registree,
                FurnitureRegistrationContext context,
                Function<BlockBehaviour.Properties, BlockBehaviour.Properties> variantBlockProperties,
                Function<Item.Properties, Item.Properties> variantItemProperties,
                FurnitureBundle.Spec<TBlock> spec
        ) {
            var key = spec.key();

            var pieceBlockProperties = this.pieceBlockProperties.getOrDefault(key, Function.identity());
            var pieceItemProperties = this.pieceItemProperties.getOrDefault(key, Function.identity());

            Function<BlockBehaviour.Properties, BlockBehaviour.Properties> composedBlockProperties = properties ->
                    pieceBlockProperties.apply(
                            variantBlockProperties.apply(
                                    spec.blockProperties().apply(
                                            key.applyBlockProperties(
                                                    baseBlockProperties.apply(
                                                            properties
                                                    )
                                            )
                                    )
                            )
                    );

            Function<Item.Properties, Item.Properties> composedItemProperties = properties ->
                    pieceItemProperties.apply(
                            variantItemProperties.apply(
                                    spec.itemProperties().apply(
                                            key.applyItemProperties(
                                                    baseItemProperties.apply(properties)
                                            )
                                    )
                            )
                    );

            var dyeScheme = pieceDyeSchemeOverride.getOrDefault(key, this.dyeScheme);

            if(dyeScheme == null) {
                return Either.left(spec.type().register(
                        registree,
                        context,
                        key,
                        composedBlockProperties,
                        composedItemProperties
                ));
            } else {
                return Either.right(dyeScheme.register(
                        registree,
                        context,
                        key,
                        spec.type(),
                        composedBlockProperties,
                        composedItemProperties
                ));
            }
        }
    }
}
