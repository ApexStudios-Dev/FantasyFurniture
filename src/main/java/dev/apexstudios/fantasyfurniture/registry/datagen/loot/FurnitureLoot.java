package dev.apexstudios.fantasyfurniture.registry.datagen.loot;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.properties.Property;

public interface FurnitureLoot {
    static FurnitureBlockLootHandler<SlabBlock> slab() {
        return (provider, _, entry) -> {
            var block = entry.block().value();
            provider.add(block, provider.createSlabItemTable(block));
        };
    }

    static <TBlock extends Block, TValue extends Enum<TValue> & StringRepresentable> FurnitureBlockLootHandler<TBlock> singlePartCondition(
            Property<TValue> property,
            TValue value
    ) {
        return (provider, _, entry) -> {
            var block = entry.block().value();
            provider.add(block, provider.createSinglePropConditionTable(block, property, value));
        };
    }

    static <TBlock extends Block> FurnitureBlockLootHandler<TBlock> container() {
        return (provider, _, entry) -> {
            var block = entry.block().value();
            provider.add(block, provider.createNameableBlockEntityTable(block));
        };
    }
}
