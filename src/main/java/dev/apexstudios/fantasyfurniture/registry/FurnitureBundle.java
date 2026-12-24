package dev.apexstudios.fantasyfurniture.registry;

import dev.apexstudios.fantasyfurniture.block.IFurnitureBlock;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class FurnitureBundle {
    private final List<Spec<?>> specs;

    private FurnitureBundle(List<Spec<?>> specs) {
        this.specs = Collections.unmodifiableList(specs);
    }

    public List<Spec<?>> specs() {
        return specs;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private final List<Spec<?>> rawSpecs = new LinkedList<>();
        private final Map<FurnitureKey<?>, Function<BlockBehaviour.Properties, BlockBehaviour.Properties>> pieceBlockProperties = new HashMap<>();
        private final Map<FurnitureKey<?>, Function<Item.Properties, Item.Properties>> pieceItemProperties = new HashMap<>();
        private Function<BlockBehaviour.Properties, BlockBehaviour.Properties> baseBlockProperties = Function.identity();
        private Function<Item.Properties, Item.Properties> baseItemProperties = Function.identity();

        private Builder() { }

        public Builder baseBlockProperties(Function<BlockBehaviour.Properties, BlockBehaviour.Properties> baseBlockProperties) {
            this.baseBlockProperties = baseBlockProperties;
            return this;
        }

        public Builder baseItemProperties(Function<Item.Properties, Item.Properties> baseItemProperties) {
            this.baseItemProperties = baseItemProperties;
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

        public <TBlock extends Block & IFurnitureBlock> Builder with(
                FurnitureKey<TBlock> key,
                FurnitureType<TBlock> type,
                Function<BlockBehaviour.Properties, BlockBehaviour.Properties> blockProperties,
                Function<Item.Properties, Item.Properties> itemProperties
        ) {
            rawSpecs.removeIf(spec -> spec.key == key);
            rawSpecs.add(new Spec<>(key, type, blockProperties, itemProperties));
            return this;
        }

        public <TBlock extends Block & IFurnitureBlock> Builder with(
                FurnitureKey<TBlock> key,
                FurnitureType<TBlock> type,
                Function<BlockBehaviour.Properties, BlockBehaviour.Properties> blockProperties
        ) {
            return with(key, type, blockProperties, Function.identity());
        }

        public <TBlock extends Block & IFurnitureBlock> Builder with(FurnitureKey<TBlock> key, FurnitureType<TBlock> type) {
            return with(key, type, Function.identity());
        }

        public Builder with(FurnitureBundle bundle) {
            rawSpecs.addAll(bundle.specs);
            return this;
        }

        public FurnitureBundle build() {
            var baked = new ArrayList<Spec<?>>(rawSpecs.size());

            for(var raw : rawSpecs) {
                baked.add(bakeSpec(raw));
            }

            return new FurnitureBundle(baked);
        }

        private <TBlock extends Block & IFurnitureBlock> Spec<TBlock> bakeSpec(Spec<TBlock> spec) {
            var pieceBlockProperties = this.pieceBlockProperties.getOrDefault(spec.key, Function.identity());
            var pieceItemProperties = this.pieceItemProperties.getOrDefault(spec.key, Function.identity());

            Function<BlockBehaviour.Properties, BlockBehaviour.Properties> composedBlockProperties = properties ->
                    pieceBlockProperties.apply(baseBlockProperties.apply(spec.blockProperties.apply(properties)));

            Function<Item.Properties, Item.Properties> composedItemProperties = properties ->
                    pieceItemProperties.apply(baseItemProperties.apply(spec.itemProperties.apply(properties)));

            return new Spec<>(spec.key, spec.type, composedBlockProperties, composedItemProperties);
        }
    }

    public record Spec<TBlock extends Block & IFurnitureBlock>(
            FurnitureKey<TBlock> key,
            FurnitureType<TBlock> type,
            Function<BlockBehaviour.Properties, BlockBehaviour.Properties> blockProperties,
            Function<Item.Properties, Item.Properties> itemProperties
    ) { }
}
