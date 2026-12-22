package dev.apexstudios.fantasyfurniture.registry.dye;

import dev.apexstudios.fantasyfurniture.registry.FurnitureEntry;
import dev.apexstudios.fantasyfurniture.registry.FurnitureKey;
import dev.apexstudios.fantasyfurniture.registry.FurnitureRegistrationContext;
import dev.apexstudios.fantasyfurniture.registry.FurnitureType;
import dev.apexstudios.registree.api.Registree;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ColorCollection;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.MapColor;

// Note: Dyeable blocks are not registered as auxiliary
// due to them being collected via Group.forEach
public interface DyeSchemes {
    DyeScheme PER_BLOCK = new DyeScheme() {
        @Override
        public <TBlock extends Block> DyeableFurniture<TBlock> register(
                Registree registree,
                FurnitureRegistrationContext context,
                FurnitureKey<TBlock> key,
                FurnitureType<TBlock> type,
                Function<BlockBehaviour.Properties, BlockBehaviour.Properties> blockProperties,
                Function<Item.Properties, Item.Properties> itemProperties
        ) {
            return new PerBlockDyeable<>(null, registerBlocks(registree, context, key, type, blockProperties, itemProperties));
        }
    };

    DyeScheme PER_BLOCK_UNCOLORED = new DyeScheme() {
        @Override
        public <TBlock extends Block> DyeableFurniture<TBlock> register(
                Registree registree,
                FurnitureRegistrationContext context,
                FurnitureKey<TBlock> key,
                FurnitureType<TBlock> type,
                Function<BlockBehaviour.Properties, BlockBehaviour.Properties> blockProperties,
                Function<Item.Properties, Item.Properties> itemProperties
        ) {
            var colored = registerBlocks(registree, context, key, type, blockProperties, itemProperties);
            var uncolored = type.register(registree, context, key, blockProperties, itemProperties);
            // context.registerAuxiliary(key, uncolored.block());
            return new PerBlockDyeable<>(uncolored, colored);
        }
    };

    static DyeScheme blockState(EnumProperty<DyeColor> property) {
        return new DyeScheme() {
            @Override
            public <TBlock extends Block> DyeableFurniture<TBlock> register(
                    Registree registree,
                    FurnitureRegistrationContext context,
                    FurnitureKey<TBlock> key,
                    FurnitureType<TBlock> type,
                    Function<BlockBehaviour.Properties, BlockBehaviour.Properties> blockProperties,
                    Function<Item.Properties, Item.Properties> itemProperties
            ) {
                var entry = type.register(registree, context, key, blockProperties, itemProperties);
                // context.registerAuxiliary(key, entry.block());
                return new BlockStateDyeable<>(property, entry);
            }
        };
    }

    static <TValue extends Comparable<TValue>> DyeScheme blockStateUncolored(
            Property<TValue> property,
            TValue uncoloredValue,
            Function<DyeColor, TValue> colorMapper
    ) {
        return new DyeScheme() {
            @Override
            public <TBlock extends Block> DyeableFurniture<TBlock> register(
                    Registree registree,
                    FurnitureRegistrationContext context,
                    FurnitureKey<TBlock> key,
                    FurnitureType<TBlock> type,
                    Function<BlockBehaviour.Properties, BlockBehaviour.Properties> blockProperties,
                    Function<Item.Properties, Item.Properties> itemProperties
            ) {
                var entry = type.register(registree, context, key, blockProperties, itemProperties);
                // context.registerAuxiliary(key, entry.block());
                return new BlockStateUncoloredDyeable<>(entry, property, uncoloredValue, colorMapper);
            }
        };
    }

    static <TBlock extends Block> ColorCollection<FurnitureEntry<TBlock>> registerBlocks(
            Registree registree,
            FurnitureRegistrationContext context,
            FurnitureKey<TBlock> key,
            FurnitureType<TBlock> type,
            Function<BlockBehaviour.Properties, BlockBehaviour.Properties> blockProperties,
            Function<Item.Properties, Item.Properties> itemProperties
    ) {
        return ColorCollection.VALUES.map(color -> {
            var scopedContext = DyeSchemes.prefixedContext(context, color.getSerializedName());
            var coloredProperties = blockProperties.andThen(properties -> properties.mapColor(MapColor.DYE_TO_DEFAULT_COLOR.pick(color)));
            var entry = type.register(registree, scopedContext, key, coloredProperties, itemProperties);
            // context.registerAuxiliary(key, entry.block());
            return entry;
        });
    }

    static FurnitureRegistrationContext prefixedContext(
            FurnitureRegistrationContext delegate,
            String colorPrefix
    ) {
        return new FurnitureRegistrationContext() {
            @Override
            public String identifier() {
                return delegate.identifier();
            }

            @Override
            public String resolveName(String suffix) {
                return delegate.resolveName(colorPrefix + '_' + suffix);
            }

            @Override
            public <TBlock extends Block> Optional<FurnitureEntry<TBlock>> get(FurnitureKey<TBlock> key) {
                return delegate.get(key);
            }

            @Override
            public void registerAuxiliary(FurnitureKey<?> key, Supplier<? extends Block> additional) {
                delegate.registerAuxiliary(key, additional);
            }
        };
    }
}
