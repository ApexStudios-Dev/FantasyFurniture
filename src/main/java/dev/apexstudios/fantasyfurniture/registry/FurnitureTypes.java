package dev.apexstudios.fantasyfurniture.registry;

import dev.apexstudios.fantasyfurniture.block.BaseFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.CeilingHangingSignFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.FenceFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.FenceGateFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.IFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.MultiFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.PressurePlateFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.SlabFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.StairFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.StandingSignFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.TrapDoorFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.WallHangingSignFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.WallSignFurnitureBlock;
import dev.apexstudios.registree.api.util.BlockRegistrations;
import dev.apexstudios.registree.api.util.ItemRegistrations;
import java.util.function.BiFunction;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;

public interface FurnitureTypes {
    FurnitureType<BaseFurnitureBlock> BRICKS = simple(BaseFurnitureBlock::new);
    FurnitureType<BaseFurnitureBlock> PLANKS = simple(BaseFurnitureBlock::new);
    FurnitureType<SlabFurnitureBlock> SLAB = simple(SlabFurnitureBlock::new);
    FurnitureType<FenceFurnitureBlock> FENCE = simple(FenceFurnitureBlock::new);

    FurnitureType<BaseFurnitureBlock> CHAIR = simple(BaseFurnitureBlock::new);
    FurnitureType<BaseFurnitureBlock> STOOL = simple(BaseFurnitureBlock::new);
    FurnitureType<MultiFurnitureBlock> BENCH = simple(MultiFurnitureBlock::new);
    FurnitureType<BaseFurnitureBlock> SOFA = simple(BaseFurnitureBlock::new);
    FurnitureType<BaseFurnitureBlock> CUSHION = simple(BaseFurnitureBlock::new);

    FurnitureType<BaseFurnitureBlock> BED_SINGLE = simple(BaseFurnitureBlock::new);
    FurnitureType<BaseFurnitureBlock> BED_DOUBLE = simple(BaseFurnitureBlock::new);

    FurnitureType<BaseFurnitureBlock> TABLE = simple(BaseFurnitureBlock::new);
    FurnitureType<BaseFurnitureBlock> DESK = simple(BaseFurnitureBlock::new);
    FurnitureType<BaseFurnitureBlock> COUNTER = simple(BaseFurnitureBlock::new);
    FurnitureType<BaseFurnitureBlock> SHELF = simple(BaseFurnitureBlock::new);

    FurnitureType<BaseFurnitureBlock> CHEST = simple(BaseFurnitureBlock::new);
    FurnitureType<BaseFurnitureBlock> DRAWER = simple(BaseFurnitureBlock::new);
    FurnitureType<BaseFurnitureBlock> DRESSER = simple(BaseFurnitureBlock::new);
    FurnitureType<BaseFurnitureBlock> BOOKSHELF = simple(BaseFurnitureBlock::new);
    FurnitureType<BaseFurnitureBlock> WARDROBE = simple(BaseFurnitureBlock::new);
    FurnitureType<BaseFurnitureBlock> LOCKBOX = simple(BaseFurnitureBlock::new);
    FurnitureType<BaseFurnitureBlock> OVEN = simple(BaseFurnitureBlock::new);

    FurnitureType<BaseFurnitureBlock> CHANDELIER = simple(BaseFurnitureBlock::new);
    FurnitureType<BaseFurnitureBlock> FLOOR_LIGHT = simple(BaseFurnitureBlock::new);
    FurnitureType<BaseFurnitureBlock> WALL_LIGHT = simple(BaseFurnitureBlock::new);

    FurnitureType<BaseFurnitureBlock> DOOR_SINGLE = simple(BaseFurnitureBlock::new);
    FurnitureType<BaseFurnitureBlock> DOOR_DOUBLE = simple(BaseFurnitureBlock::new);
    FurnitureType<BaseFurnitureBlock> PAINTING_SMALL = simple(BaseFurnitureBlock::new);
    FurnitureType<BaseFurnitureBlock> PAINTING_WIDE = simple(BaseFurnitureBlock::new);

    static <TBlock extends Block & IFurnitureBlock> FurnitureType<TBlock> simpleWithContext(
            FurnitureBlockFactory<TBlock> blockFactory,
            BiFunction<TBlock, Item.Properties, ? extends Item> itemFactory
    ) {
        return (registree, context, key, blockProperties, itemProperties) -> {
            var block = BlockRegistrations.register(
                    registree,
                    context.resolveName(key),
                    properties -> blockFactory.create(context, context.getBlockCollection(), key, properties),
                    blockProperties::apply
            );

            var item = ItemRegistrations.registerForBlock(registree, block, itemFactory, itemProperties::apply);
            return new FurnitureEntry.Simple<>(key, block, item);
        };
    }

    static <TBlock extends Block & IFurnitureBlock> FurnitureType<TBlock> simpleWithContext(FurnitureBlockFactory<TBlock> blockFactory) {
        return simpleWithContext(blockFactory, BlockItem::new);
    }

    static <TBlock extends Block & IFurnitureBlock> FurnitureType<TBlock> simple(FurnitureBlockFactory.WithoutContext<TBlock> blockFactory) {
        return simple(blockFactory, BlockItem::new);
    }

    static <TBlock extends Block & IFurnitureBlock> FurnitureType<TBlock> simple(
            FurnitureBlockFactory.WithoutContext<TBlock> blockFactory,
            BiFunction<TBlock, Item.Properties, ? extends Item> itemFactory
    ) {
        return simpleWithContext(
                (_, blocks, key, properties) -> blockFactory.create(blocks, key, properties),
                itemFactory
        );
    }

    static FurnitureType<StandingSignFurnitureBlock> sign(WoodType woodType) {
        return (registree, context, key, blockProperties, itemProperties) -> {
            var standing = BlockRegistrations.register(
                    registree,
                    context.resolveName(key),
                    properties -> new StandingSignFurnitureBlock(context.getBlockCollection(), key, woodType, properties),
                    blockProperties::apply
            );

            var wall = BlockRegistrations.register(
                    registree,
                    context.resolveName("wall_sign"),
                    properties -> new WallSignFurnitureBlock(context.getBlockCollection(), key, woodType, properties),
                    properties -> blockProperties.apply(properties).overrideLootTable(standing.value().getLootTable()).overrideDescription(standing.value().getDescriptionId())
            );

            var item = ItemRegistrations.registerForBlock(
                    registree,
                    standing,
                    (block, properties) -> new StandingAndWallBlockItem(block, wall.value(), Direction.DOWN, properties),
                    itemProperties::apply
            );

            context.registerAuxiliary(key, wall);
            return new FurnitureEntry.StandingSign(key, standing, wall, item);
        };
    }

    static FurnitureType<CeilingHangingSignFurnitureBlock> hangingSign(WoodType woodType) {
        return (registree, context, key, blockProperties, itemProperties) -> {
            var ceiling = BlockRegistrations.register(
                    registree,
                    context.resolveName(key),
                    properties -> new CeilingHangingSignFurnitureBlock(context.getBlockCollection(), key, woodType, properties),
                    blockProperties::apply
            );

            var wall = BlockRegistrations.register(
                    registree,
                    context.resolveName("wall_hanging_sign"),
                    properties -> new WallHangingSignFurnitureBlock(context.getBlockCollection(), key, woodType, properties),
                    properties -> blockProperties.apply(properties).overrideLootTable(ceiling.value().getLootTable()).overrideDescription(ceiling.value().getDescriptionId())
            );

            var item = ItemRegistrations.registerForBlock(
                    registree,
                    ceiling,
                    (block, properties) -> new HangingSignItem(block, wall.value(), properties),
                    itemProperties::apply
            );

            context.registerAuxiliary(key, wall);
            return new FurnitureEntry.HangingSign(key, ceiling, wall, item);
        };
    }

    static FurnitureType<StairFurnitureBlock> stairs(FurnitureKey<?> baseBlock) {
        return simpleWithContext((context, blocks, key, properties) -> new StairFurnitureBlock(
                blocks,
                key,
                context.defaultBlockStateOf(baseBlock),
                properties
        ));
    }

    static FurnitureType<FenceGateFurnitureBlock> fenceGate(WoodType woodType) {
        return simple((blocks, key, properties) -> new FenceGateFurnitureBlock(
                blocks,
                key,
                woodType,
                properties
        ));
    }

    static FurnitureType<TrapDoorFurnitureBlock> trapDoor(BlockSetType blockSetType) {
        return simple((blocks, key, properties) -> new TrapDoorFurnitureBlock(
                blocks,
                key,
                blockSetType,
                properties
        ));
    }

    static FurnitureType<PressurePlateFurnitureBlock> pressurePlate(BlockSetType blockSetType) {
        return simple((blocks, key, properties) -> new PressurePlateFurnitureBlock(
                blocks,
                key,
                blockSetType,
                properties
        ));
    }
}
