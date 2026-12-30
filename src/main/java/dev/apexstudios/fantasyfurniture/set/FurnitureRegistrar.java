package dev.apexstudios.fantasyfurniture.set;

import dev.apexstudios.fantasyfurniture.block.FurnitureBlock;
import dev.apexstudios.registree.api.Registree;
import dev.apexstudios.registree.api.util.BlockRegistrations;
import dev.apexstudios.registree.api.util.ItemRegistrations;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.WoodType;

@FunctionalInterface
public interface FurnitureRegistrar<TEntry extends FurnitureEntry> {
    TEntry register(
            Registree registree,
            FurnitureKey<TEntry> key,
            UnaryOperator<String> nameResolver,
            UnaryOperator<BlockBehaviour.Properties> blockProperties,
            UnaryOperator<Item.Properties> itemProperties
    );

    static <TBlock extends Block> FurnitureRegistrar<FurnitureEntry.Simple<TBlock>> simple(Function<BlockBehaviour.Properties, TBlock> factory) {
        return (registree, key, nameResolver, blockProperties, itemProperties) -> {
            var block = BlockRegistrations.register(
                    registree,
                    nameResolver.apply(key.name()),
                    factory,
                    blockProperties
            );

            var item = ItemRegistrations.registerForBlock(
                    registree,
                    block,
                    BlockItem::new,
                    itemProperties
            );

            return new FurnitureEntry.Simple<>(block, item);
        };
    }

    static FurnitureRegistrar<FurnitureEntry.Simple<FurnitureBlock>> block() {
        return simple(FurnitureBlock::new);
    }

    static FurnitureRegistrar<FurnitureEntry.Sign> sign(WoodType woodType) {
        return (registree, key, nameResolver, blockProperties, itemProperties) -> {
            var standing = BlockRegistrations.register(
                    registree,
                    nameResolver.apply(key.name()),
                    properties -> new StandingSignBlock(woodType, properties),
                    blockProperties
            );

            var wall = BlockRegistrations.register(
                    registree,
                    nameResolver.apply("wall_sign"),
                    properties -> new WallSignBlock(woodType, properties),
                    properties -> blockProperties.apply(properties)
                            .overrideLootTable(standing.value().getLootTable())
                            .overrideDescription(standing.value().getDescriptionId())
            );

            var item = ItemRegistrations.registerForBlock(
                    registree,
                    standing,
                    (block, properties) -> new StandingAndWallBlockItem(block, wall.value(), Direction.DOWN, properties),
                    itemProperties
            );

            return new FurnitureEntry.Sign(standing, wall, item);
        };
    }

    static FurnitureRegistrar<FurnitureEntry.HangingSign> hangingSign(WoodType woodType) {
        return (registree, key, nameResolver, blockProperties, itemProperties) -> {
            var ceiling = BlockRegistrations.register(
                    registree,
                    nameResolver.apply(key.name()),
                    properties -> new CeilingHangingSignBlock(woodType, properties),
                    blockProperties
            );

            var wall = BlockRegistrations.register(
                    registree,
                    nameResolver.apply("wall_hanging_sign"),
                    properties -> new WallHangingSignBlock(woodType, properties),
                    properties -> blockProperties.apply(properties)
                            .overrideLootTable(ceiling.value().getLootTable())
                            .overrideDescription(ceiling.value().getDescriptionId())
            );

            var item = ItemRegistrations.registerForBlock(
                    registree,
                    ceiling,
                    (block, properties) -> new HangingSignItem(block, wall.value(), properties),
                    itemProperties
            );

            return new FurnitureEntry.HangingSign(ceiling, wall, item);
        };
    }
}
