package dev.apexstudios.fantasyfurniture.registry;

import dev.apexstudios.registree.api.util.BlockRegistrations;
import dev.apexstudios.registree.api.util.ItemRegistrations;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;

public interface FurnitureTypes {
    FurnitureType<Block> PLANKS = simple(Block::new);
    FurnitureType<SlabBlock> SLAB = simple(SlabBlock::new);
    FurnitureType<FenceBlock> FENCE = simple(FenceBlock::new);

    FurnitureType<Block> CHAIR = simple(Block::new);
    FurnitureType<Block> STOOL = simple(Block::new);
    FurnitureType<Block> BENCH = simple(Block::new);
    FurnitureType<Block> SOFA = simple(Block::new);
    FurnitureType<Block> CUSHION = simple(Block::new);

    FurnitureType<Block> BED_SINGLE = simple(Block::new);
    FurnitureType<Block> BED_DOUBLE = simple(Block::new);

    FurnitureType<Block> TABLE = simple(Block::new);
    FurnitureType<Block> DESK = simple(Block::new);
    FurnitureType<Block> COUNTER = simple(Block::new);
    FurnitureType<Block> SHELF = simple(Block::new);

    FurnitureType<Block> CHEST = simple(Block::new);
    FurnitureType<Block> DRAWER = simple(Block::new);
    FurnitureType<Block> DRESSER = simple(Block::new);
    FurnitureType<Block> BOOKSHELF = simple(Block::new);
    FurnitureType<Block> WARDROBE = simple(Block::new);
    FurnitureType<Block> LOCKBOX = simple(Block::new);
    FurnitureType<Block> OVEN = simple(Block::new);

    FurnitureType<Block> CHANDELIER = simple(Block::new);
    FurnitureType<Block> FLOOR_LIGHT = simple(Block::new);
    FurnitureType<Block> WALL_LIGHT = simple(Block::new);

    FurnitureType<Block> DOOR_SINGLE = simple(Block::new);
    FurnitureType<Block> DOOR_DOUBLE = simple(Block::new);
    FurnitureType<Block> PAINTING_SMALL = simple(Block::new);
    FurnitureType<Block> PAINTING_WIDE = simple(Block::new);

    static <TBlock extends Block> FurnitureType<TBlock> simpleWithContext(
            BiFunction<FurnitureRegistrationContext, BlockBehaviour.Properties, TBlock> blockFactory,
            BiFunction<TBlock, Item.Properties, ? extends Item> itemFactory
    ) {
        return (registree, context, key, blockProperties, itemProperties) -> {
            var block = BlockRegistrations.register(registree, context.resolveName(key), properties -> blockFactory.apply(context, properties), blockProperties::apply);
            var item = ItemRegistrations.registerForBlock(registree, block, itemFactory, itemProperties::apply);
            return new FurnitureEntry.Simple<>(key, block, item);
        };
    }

    static <TBlock extends Block> FurnitureType<TBlock> simpleWithContext(
            BiFunction<FurnitureRegistrationContext, BlockBehaviour.Properties, TBlock> blockFactory
    ) {
        return simpleWithContext(blockFactory, BlockItem::new);
    }

    static <TBlock extends Block> FurnitureType<TBlock> simple(Function<BlockBehaviour.Properties, TBlock> blockFactory) {
        return simpleWithContext((_, properties) -> blockFactory.apply(properties));
    }

    static <TBlock extends Block> FurnitureType<TBlock> simple(
            Function<BlockBehaviour.Properties, TBlock> blockFactory,
            BiFunction<TBlock, Item.Properties, ? extends Item> itemFactory
    ) {
        return simpleWithContext((_, properties) -> blockFactory.apply(properties), itemFactory);
    }

    static FurnitureType<StandingSignBlock> sign(WoodType woodType) {
        return (registree, context, key, blockProperties, itemProperties) -> {
            var standing = BlockRegistrations.register(
                    registree,
                    context.resolveName(key),
                    properties -> new StandingSignBlock(woodType, properties),
                    blockProperties::apply
            );

            var wall = BlockRegistrations.register(
                    registree,
                    context.resolveName("wall_sign"),
                    properties -> new WallSignBlock(woodType, properties),
                    properties -> properties.overrideLootTable(standing.value().getLootTable()).overrideDescription(standing.value().getDescriptionId())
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

    static FurnitureType<CeilingHangingSignBlock> hangingSign(WoodType woodType) {
        return (registree, context, key, blockProperties, itemProperties) -> {
            var ceiling = BlockRegistrations.register(
                    registree,
                    context.resolveName(key),
                    properties -> new CeilingHangingSignBlock(woodType, properties),
                    blockProperties::apply
            );

            var wall = BlockRegistrations.register(
                    registree,
                    context.resolveName("wall_hanging_sign"),
                    properties -> new WallHangingSignBlock(woodType, properties),
                    properties -> properties.overrideLootTable(ceiling.value().getLootTable()).overrideDescription(ceiling.value().getDescriptionId())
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

    static FurnitureType<StairBlock> stairs(FurnitureKey<?> baseBlock) {
        return simpleWithContext((context, properties) -> new StairBlock(context.defaultBlockStateOf(baseBlock), properties));
    }

    static FurnitureType<FenceGateBlock> fenceGate(WoodType woodType) {
        return simple(properties -> new FenceGateBlock(woodType, properties));
    }

    static FurnitureType<TrapDoorBlock> trapDoor(BlockSetType blockSetType) {
        return simple(properties -> new TrapDoorBlock(blockSetType, properties));
    }

    static FurnitureType<PressurePlateBlock> pressurePlate(BlockSetType blockSetType) {
        return simple(properties -> new PressurePlateBlock(blockSetType, properties));
    }
}
