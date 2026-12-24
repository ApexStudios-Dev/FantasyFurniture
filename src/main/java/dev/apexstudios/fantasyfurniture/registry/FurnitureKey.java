package dev.apexstudios.fantasyfurniture.registry;

import dev.apexstudios.fantasyfurniture.block.IFurnitureBlock;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class FurnitureKey<TBlock extends Block & IFurnitureBlock> {
    private static final Map<String, FurnitureKey<?>> KEYS = new ConcurrentHashMap<>();

    private final String name;
    private final Function<BlockBehaviour.Properties, BlockBehaviour.Properties> blockProperties;
    private final Function<Item.Properties, Item.Properties> itemProperties;

    private FurnitureKey(
            String name,
            Function<BlockBehaviour.Properties, BlockBehaviour.Properties> blockProperties,
            Function<Item.Properties, Item.Properties> itemProperties
    ) {
        this.name = name;
        this.blockProperties = blockProperties;
        this.itemProperties = itemProperties;
    }

    public String name() {
        return name;
    }

    public BlockBehaviour.Properties applyBlockProperties(BlockBehaviour.Properties properties) {
        return blockProperties.apply(properties);
    }

    public Item.Properties applyItemProperties(Item.Properties properties) {
        return itemProperties.apply(properties);
    }

    @Override
    public boolean equals(Object obj) {
        if(this == obj) {
            return true;
        }

        if(obj instanceof FurnitureKey<?> other) {
            return name.equals(other.name);
        }

        return false;
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }

    @Override
    public String toString() {
        return name;
    }

    @SuppressWarnings("unchecked")
    public static <TBlock extends Block & IFurnitureBlock> FurnitureKey<TBlock> of(
            String name,
            Function<BlockBehaviour.Properties, BlockBehaviour.Properties> blockProperties,
            Function<Item.Properties, Item.Properties> itemProperties
    ) {
        return (FurnitureKey<TBlock>) KEYS.computeIfAbsent(name, _ -> new FurnitureKey<>(
                name,
                blockProperties,
                itemProperties
        ));
    }

    public static <TBlock extends Block & IFurnitureBlock> FurnitureKey<TBlock> of(
            String name,
            Function<BlockBehaviour.Properties, BlockBehaviour.Properties> blockProperties
    ) {
        return of(name, blockProperties, Function.identity());
    }

    public static <TBlock extends Block & IFurnitureBlock> FurnitureKey<TBlock> of(String name) {
        return of(name, Function.identity());
    }
}
