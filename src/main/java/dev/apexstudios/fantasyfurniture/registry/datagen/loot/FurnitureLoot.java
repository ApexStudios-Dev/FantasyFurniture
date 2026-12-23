package dev.apexstudios.fantasyfurniture.registry.datagen.loot;

import dev.apexstudios.fantasyfurniture.block.IFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.SlabFurnitureBlock;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.Property;

public interface FurnitureLoot {
    static FurnitureBlockLootHandler<SlabFurnitureBlock> slab() {
        return (provider, _, entry) -> {
            var block = entry.block().value();
            provider.add(block, provider.createSlabItemTable(block));
        };
    }

    static <TBlock extends Block & IFurnitureBlock, TValue extends Enum<TValue> & StringRepresentable> FurnitureBlockLootHandler<TBlock> singlePartCondition(
            Property<TValue> property,
            TValue value
    ) {
        return (provider, _, entry) -> {
            var block = entry.block().value();
            provider.add(block, provider.createSinglePropConditionTable(block, property, value));
        };
    }

    static <TBlock extends Block & IFurnitureBlock> FurnitureBlockLootHandler<TBlock> container() {
        return (provider, _, entry) -> {
            var block = entry.block().value();
            provider.add(block, provider.createNameableBlockEntityTable(block));
        };
    }
}
