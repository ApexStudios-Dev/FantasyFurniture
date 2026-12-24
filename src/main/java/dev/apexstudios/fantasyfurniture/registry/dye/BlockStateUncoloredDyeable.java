package dev.apexstudios.fantasyfurniture.registry.dye;

import dev.apexstudios.fantasyfurniture.block.IFurnitureBlock;
import dev.apexstudios.fantasyfurniture.registry.FurnitureEntry;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.util.CommonColors;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import org.jspecify.annotations.Nullable;

public record BlockStateUncoloredDyeable<TBlock extends Block & IFurnitureBlock, TValue extends Comparable<TValue>>(
        FurnitureEntry<TBlock> entry,
        Property<TValue> property,
        TValue uncoloredValue,
        Function<DyeColor, TValue> colorToValueMapper,
        Function<TValue, DyeColor> valueToColorMapper
) implements DyeableFurniture<TBlock> {
    @Override
    public FurnitureEntry<TBlock> pick(DyeColor color) {
        return entry;
    }

    @Override
    public Optional<FurnitureEntry<TBlock>> uncolored() {
        return Optional.of(entry);
    }

    @Override
    public BlockState undyedBlockState(BlockState currentBlockState) {
        return currentBlockState.setValue(property, uncoloredValue);
    }

    @Override
    public BlockState dyedBlockState(BlockState currentBlockState, ItemStack heldItemStack) {
        var targetColor = DyeColor.getColor(heldItemStack);

        if(targetColor == null) {
            return undyedBlockState(currentBlockState);
        }

        return currentBlockState.setValue(property, colorToValueMapper.apply(targetColor));
    }

    @Override
    public boolean shouldKeepBlockEntity(BlockState oldBlockState) {
        return oldBlockState.is(entry.block());
    }

    @Override
    public void registerBlockProperty(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(property);
    }

    @Override
    public BlockState withDefaultProperty(BlockState defaultBlockState) {
        return defaultBlockState.setValue(property, uncoloredValue);
    }

    @Override
    public void forEachWithColor(BiConsumer<@Nullable DyeColor, FurnitureEntry<TBlock>> action) {
        action.accept(null, entry);
    }

    @Override
    public void forEach(Consumer<FurnitureEntry<TBlock>> consumer) {
        consumer.accept(entry);
    }

    @Override
    public int getTintColor(BlockState blockState) {
        var value = blockState.getValueOrElse(property, uncoloredValue);

        if(value == uncoloredValue) {
            return CommonColors.WHITE;
        }

        var color = valueToColorMapper.apply(value);
        return CommonColors.TEXTURE_TINT_COLORS.pick(color);
    }
}
