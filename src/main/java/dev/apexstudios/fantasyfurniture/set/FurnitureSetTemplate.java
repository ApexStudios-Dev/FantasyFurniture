package dev.apexstudios.fantasyfurniture.set;

import dev.apexstudios.registree.api.Registree;
import dev.apexstudios.registree.api.util.CreativeModeTabRegistrations;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;

public final class FurnitureSetTemplate {
    private final Function<BlockBehaviour.Properties, BlockBehaviour.Properties> baseBlockProperties;
    private final Function<Item.Properties, Item.Properties> baseItemProperties;
    private final BlockSetType baseBlockSetType;
    private final Function<BlockSetType, BlockSetType> blockSetTypeModifier;
    private final WoodType baseWoodType;
    private final Function<WoodType, WoodType> woodTypeModifier;
    private final Map<FurnitureKey<?>, Spec<?>> specs;
    private final List<Function<FurnitureSetContext, Spec<?>>> contextualSpecs;
    private final FurnitureKey<?> tabIcon;

    private FurnitureSetTemplate(Builder builder) {
        baseBlockProperties = builder.baseBlockProperties;
        baseItemProperties = builder.baseItemProperties;
        baseBlockSetType = builder.baseBlockSetType;
        blockSetTypeModifier = builder.blockSetTypeModifier;
        baseWoodType = builder.baseWoodType;
        woodTypeModifier = builder.woodTypeModifier;
        specs = Collections.unmodifiableMap(new LinkedHashMap<>(builder.specs));
        contextualSpecs = List.copyOf(builder.contextualSpecs);
        tabIcon = builder.tabIcon;
    }

    public Builder derive() {
        return new Builder(this);
    }

    public FurnitureSet bake(Registree registree, String id) {
        return bake(registree, id, false);
    }

    public FurnitureVariants bakeVariants(Registree registree, String... variants) {
        var sets = new LinkedHashMap<String, FurnitureSet>();

        for(var variant : variants) {
            sets.put(variant, bake(registree, variant, true));
        }

        return new FurnitureVariants(sets);
    }

    private FurnitureSet bake(Registree registree, String id, boolean prefixId) {
        var blockSetType = blockSetTypeModifier.apply(baseBlockSetType);
        var woodTypeRaw = woodTypeModifier.apply(baseWoodType);

        var woodType = new WoodType(
                registree.id(id),
                blockSetType,
                woodTypeRaw.blockSoundSet(),
                woodTypeRaw.hangingSignSoundSet(),
                woodTypeRaw.fenceGateClose(),
                woodTypeRaw.fenceGateOpen()
        );

        var registered = new LinkedHashMap<FurnitureKey<?>, FurnitureEntry>();
        UnaryOperator<String> nameResolver = suffix -> prefixId ? id + '_' + suffix : suffix;

        for(var spec : specs.values()) {
            registered.put(spec.key(), registerSpec(registree, nameResolver, spec));
        }

        var context = new FurnitureSetContext() {
            @Override
            public WoodType woodType() {
                return woodType;
            }

            @Override
            @SuppressWarnings("unchecked")
            public <TEntry extends FurnitureEntry> Optional<TEntry> get(FurnitureKey<TEntry> key) {
                return Optional.ofNullable((TEntry) registered.get(key));
            }
        };

        for(var factory : contextualSpecs) {
            var spec = factory.apply(context);
            registered.put(spec.key(), registerSpec(registree, nameResolver, spec));
        }

        var tabKey = CreativeModeTabRegistrations.register(
                registree,
                prefixId ? id + "_items" : "items",
                () -> {
                    var icon = registered.get(tabIcon);

                    if(icon == null) {
                        icon = registered.values().stream().findFirst().orElse(null);
                    }

                    if(icon == null) {
                        return ItemStack.EMPTY;
                    }

                    return new ItemStack(icon.primaryItem().value());
                },
                output -> registered.values().forEach(entry -> entry.items().forEach(output::accept))
        );

        return new FurnitureSet(id, tabKey, registered, woodType);
    }

    private <TEntry extends FurnitureEntry> TEntry registerSpec(
            Registree registree,
            UnaryOperator<String> nameResolver,
            Spec<TEntry> spec
    ) {
        UnaryOperator<BlockBehaviour.Properties> blockProps = properties -> spec.blockProperties().apply(baseBlockProperties.apply(properties));
        UnaryOperator<Item.Properties> itemProps = properties -> spec.itemProperties().apply(baseItemProperties.apply(properties));
        return spec.registrar().register(registree, spec.key(), nameResolver, blockProps, itemProps);
    }

    public static Builder builder() {
        return new Builder();
    }

    public record Spec<TEntry extends FurnitureEntry>(
            FurnitureKey<TEntry> key,
            FurnitureRegistrar<TEntry> registrar,
            Function<BlockBehaviour.Properties, BlockBehaviour.Properties> blockProperties,
            Function<Item.Properties, Item.Properties> itemProperties
    ) {
        public Spec<TEntry> withBlockProperties(UnaryOperator<BlockBehaviour.Properties> modifier) {
            return new Spec<>(key, registrar, props -> modifier.apply(blockProperties.apply(props)), itemProperties);
        }

        public Spec<TEntry> withItemProperties(UnaryOperator<Item.Properties> modifier) {
            return new Spec<>(key, registrar, blockProperties, props -> modifier.apply(itemProperties.apply(props)));
        }
    }

    public static final class Builder {
        private Function<BlockBehaviour.Properties, BlockBehaviour.Properties> baseBlockProperties = Function.identity();
        private Function<Item.Properties, Item.Properties> baseItemProperties = Function.identity();
        private BlockSetType baseBlockSetType = BlockSetType.DEFAULT_WOOD;
        private Function<BlockSetType, BlockSetType> blockSetTypeModifier = Function.identity();
        private WoodType baseWoodType = WoodType.OAK;
        private Function<WoodType, WoodType> woodTypeModifier = Function.identity();
        private final Map<FurnitureKey<?>, Spec<?>> specs = new LinkedHashMap<>();
        private final List<Function<FurnitureSetContext, Spec<?>>> contextualSpecs = new ArrayList<>();
        private FurnitureKey<?> tabIcon = FurnitureKeys.WOOL;

        private Builder() {}

        private Builder(FurnitureSetTemplate parent) {
            this.baseBlockProperties = parent.baseBlockProperties;
            this.baseItemProperties = parent.baseItemProperties;
            this.baseBlockSetType = parent.baseBlockSetType;
            this.blockSetTypeModifier = parent.blockSetTypeModifier;
            this.baseWoodType = parent.baseWoodType;
            this.woodTypeModifier = parent.woodTypeModifier;
            this.specs.putAll(parent.specs);
            this.contextualSpecs.addAll(parent.contextualSpecs);
            this.tabIcon = parent.tabIcon;
        }

        public Builder baseBlockProperties(UnaryOperator<BlockBehaviour.Properties> modifier) {
            baseBlockProperties = baseBlockProperties.andThen(modifier);
            return this;
        }

        public Builder replaceBaseBlockProperties(UnaryOperator<BlockBehaviour.Properties> modifier) {
            baseBlockProperties = modifier;
            return this;
        }

        public Builder baseItemProperties(UnaryOperator<Item.Properties> modifier) {
            baseItemProperties = baseItemProperties.andThen(modifier);
            return this;
        }

        public Builder replaceBaseItemProperties(UnaryOperator<Item.Properties> modifier) {
            baseItemProperties = modifier;
            return this;
        }

        public Builder baseBlockSetType(BlockSetType baseBlockSetType) {
            this.baseBlockSetType = baseBlockSetType;
            this.blockSetTypeModifier = Function.identity();
            return this;
        }

        public Builder modifyBlockSetType(UnaryOperator<BlockSetType> modifier) {
            this.blockSetTypeModifier = this.blockSetTypeModifier.andThen(modifier);
            return this;
        }

        public Builder baseWoodType(WoodType baseWoodType) {
            this.baseWoodType = baseWoodType;
            this.woodTypeModifier = Function.identity();
            return this;
        }

        public Builder modifyWoodType(UnaryOperator<WoodType> modifier) {
            this.woodTypeModifier = this.woodTypeModifier.andThen(modifier);
            return this;
        }

        public Builder tabIcon(FurnitureKey<?> tabIcon) {
            this.tabIcon = tabIcon;
            return this;
        }

        public Builder withTemplate(FurnitureSetTemplate other) {
            specs.putAll(other.specs);
            contextualSpecs.addAll(other.contextualSpecs);
            return this;
        }

        public <TEntry extends FurnitureEntry> Builder with(
                FurnitureKey<TEntry> key,
                FurnitureRegistrar<TEntry> registrar,
                Function<BlockBehaviour.Properties, BlockBehaviour.Properties> blockProps,
                Function<Item.Properties, Item.Properties> itemProps
        ) {
            specs.put(key, new Spec<>(key, registrar, blockProps, itemProps));
            return this;
        }

        public <TEntry extends FurnitureEntry> Builder with(
                FurnitureKey<TEntry> key,
                FurnitureRegistrar<TEntry> registrar,
                Function<BlockBehaviour.Properties, BlockBehaviour.Properties> blockProps
        ) {
            return with(key, registrar, blockProps, Function.identity());
        }

        public <TEntry extends FurnitureEntry> Builder with(FurnitureKey<TEntry> key, FurnitureRegistrar<TEntry> registrar) {
            return with(key, registrar, Function.identity());
        }

        public <TEntry extends FurnitureEntry> Builder withContextual(Function<FurnitureSetContext, Spec<TEntry>> factory) {
            contextualSpecs.add(factory::apply);
            return this;
        }

        public Builder without(FurnitureKey<?>... keys) {
            for(var key : keys) {
                specs.remove(key);
            }

            return this;
        }

        @SuppressWarnings("unchecked")
        public <TEntry extends FurnitureEntry> Builder overrideBlockProperties(
                FurnitureKey<TEntry> key,
                Function<BlockBehaviour.Properties, BlockBehaviour.Properties> modifier
        ) {
            var existing = (Spec<TEntry>) specs.get(key);

            if(existing != null) {
                specs.put(key, new Spec<>(
                        existing.key(),
                        existing.registrar(),
                        props -> modifier.apply(existing.blockProperties().apply(props)),
                        existing.itemProperties()
                ));
            }

            return this;
        }

        @SuppressWarnings("unchecked")
        public <TEntry extends FurnitureEntry> Builder replaceBlockProperties(
                FurnitureKey<TEntry> key,
                Function<BlockBehaviour.Properties, BlockBehaviour.Properties> modifier
        ) {
            var existing = (Spec<TEntry>) specs.get(key);

            if(existing != null) {
                specs.put(key, new Spec<>(existing.key(), existing.registrar(), modifier, existing.itemProperties()));
            }

            return this;
        }

        @SuppressWarnings("unchecked")
        public <TEntry extends FurnitureEntry> Builder overrideItemProperties(
                FurnitureKey<TEntry> key,
                Function<Item.Properties, Item.Properties> modifier
        ) {
            var existing = (Spec<TEntry>) specs.get(key);

            if(existing != null) {
                specs.put(key, new Spec<>(
                        existing.key(),
                        existing.registrar(),
                        existing.blockProperties(),
                        props -> modifier.apply(existing.itemProperties().apply(props))
                ));
            }

            return this;
        }

        public Builder overrideAllBlockProperties(UnaryOperator<BlockBehaviour.Properties> modifier) {
            specs.replaceAll((_, spec) -> spec.withBlockProperties(modifier));
            contextualSpecs.replaceAll(spec -> context -> spec.apply(context).withBlockProperties(modifier));
            return this;
        }

        public Builder overrideAllItemProperties(UnaryOperator<Item.Properties> modifier) {
            specs.replaceAll((_, spec) -> spec.withItemProperties(modifier));
            contextualSpecs.replaceAll(spec -> context -> spec.apply(context).withItemProperties(modifier));
            return this;
        }

        @SuppressWarnings("unchecked")
        public <TEntry extends FurnitureEntry> Builder replaceRegistrar(
                FurnitureKey<TEntry> key,
                FurnitureRegistrar<TEntry> registrar
        ) {
            var existing = (Spec<TEntry>) specs.get(key);

            if(existing != null) {
                specs.put(key, new Spec<>(existing.key(), registrar, existing.blockProperties(), existing.itemProperties()));
            }

            return this;
        }

        public FurnitureSetTemplate build() {
            return new FurnitureSetTemplate(this);
        }
    }
}
