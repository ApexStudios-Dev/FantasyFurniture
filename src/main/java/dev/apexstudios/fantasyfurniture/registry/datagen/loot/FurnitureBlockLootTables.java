package dev.apexstudios.fantasyfurniture.registry.datagen.loot;

import dev.apexstudios.fantasyfurniture.block.IFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.SlabFurnitureBlock;
import dev.apexstudios.fantasyfurniture.registry.FurnitureKeys;
import dev.apexstudios.fantasyfurniture.registry.datagen.FurnitureDatagenHandler;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;

public interface FurnitureBlockLootTables {
    static FurnitureDatagenHandler.Action<FurnitureBlockLootProvider, SlabFurnitureBlock> slab() {
        return (provider, entry) -> {
            var block = entry.entry().block().value();
            provider.add(block, provider.createSlabItemTable(block));
        };
    }

    static <TBlock extends Block & IFurnitureBlock, TValue extends Enum<TValue> & StringRepresentable> FurnitureDatagenHandler.Action<FurnitureBlockLootProvider, TBlock> singlePartCondition(
            Property<TValue> property,
            TValue value
    ) {
        return (provider, entry) -> {
            var block = entry.entry().block().value();
            provider.add(block, provider.createSinglePropConditionTable(block, property, value));
        };
    }

    static <TBlock extends Block & IFurnitureBlock> FurnitureDatagenHandler.Action<FurnitureBlockLootProvider, TBlock> container() {
        return (provider, entry) -> {
            var block = entry.entry().block().value();
            provider.add(block, provider.createNameableBlockEntityTable(block));
        };
    }

    static <TBlock extends Block & IFurnitureBlock> FurnitureDatagenHandler.Action<FurnitureBlockLootProvider, TBlock> dropSelf() {
        return (provider, entry) -> provider.dropSelf(entry.entry().block().value());
    }

    static FurnitureDatagenHandler.Builder<FurnitureBlockLootProvider, ?> registerDefaults(FurnitureDatagenHandler.Builder<FurnitureBlockLootProvider, ?> lootTables) {
        return lootTables
                .withDefaultAction(dropSelf())
                .addAction(FurnitureKeys.BED_SINGLE, FurnitureBlockLootTables.singlePartCondition(BlockStateProperties.BED_PART, BedPart.FOOT))
                .addAction(FurnitureKeys.BED_DOUBLE, FurnitureBlockLootTables.singlePartCondition(BlockStateProperties.BED_PART, BedPart.FOOT))
                .addAction(FurnitureKeys.DOOR_SINGLE, FurnitureBlockLootTables.singlePartCondition(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER))
                .addAction(FurnitureKeys.DOOR_DOUBLE, FurnitureBlockLootTables.singlePartCondition(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER))
                .addAction(FurnitureKeys.SLAB, FurnitureBlockLootTables.slab())
                .addAction(FurnitureKeys.CHEST, FurnitureBlockLootTables.container())
                .addAction(FurnitureKeys.DRAWER, FurnitureBlockLootTables.container())
                .addAction(FurnitureKeys.DRESSER, FurnitureBlockLootTables.container())
                .addAction(FurnitureKeys.WARDROBE, FurnitureBlockLootTables.container())
                .addAction(FurnitureKeys.LOCKBOX, FurnitureBlockLootTables.container())
                .addAction(FurnitureKeys.OVEN, FurnitureBlockLootTables.container());
    }
}
