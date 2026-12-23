package dev.apexstudios.fantasyfurniture.registry.dye;

import dev.apexstudios.fantasyfurniture.block.IFurnitureBlock;
import dev.apexstudios.fantasyfurniture.registry.FurnitureEntry;
import dev.apexstudios.fantasyfurniture.util.GenericGroup;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ColorCollection;
import net.minecraft.world.level.block.Group;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import org.jspecify.annotations.Nullable;

// TODO: Default blocks should be in the mods creative mode tab while all tinted variants should be in `colored blocks` tab
public interface DyeableFurniture<TBlock extends Block & IFurnitureBlock> extends Group<FurnitureEntry<TBlock>> {
    FurnitureEntry<TBlock> pick(DyeColor color);

    Optional<FurnitureEntry<TBlock>> uncolored();

    default BlockState undyedBlockState(BlockState currentBlockState) {
        return uncolored().orElseGet(() -> pick(DyeColor.WHITE)).block().value().withPropertiesOf(currentBlockState);
    }

    default BlockState dyedBlockState(BlockState currentBlockState, ItemStack heldItemStack) {
        var targetColor = DyeColor.getColor(heldItemStack);

        if(targetColor == null) {
            return currentBlockState;
        }

        return pick(targetColor).block().value().withPropertiesOf(currentBlockState);
    }

    boolean shouldKeepBlockEntity(BlockState oldBlockState);

    default void registerBlockProperty(StateDefinition.Builder<Block, BlockState> builder) {}

    default BlockState withDefaultProperty(BlockState defaultBlockState) {
        return defaultBlockState;
    }

    int getTintColor(BlockState blockState);

    default ColorCollection<FurnitureEntry<TBlock>> asColorCollection() {
        return ColorCollection.VALUES.map(this::pick);
    }

    default void forEachWithColor(BiConsumer<@Nullable DyeColor, FurnitureEntry<TBlock>> action) {
        uncolored().ifPresent(entry -> action.accept(null, entry));

        for(var color : DyeColor.VALUES) {
            action.accept(color, pick(color));
        }
    }

    @Override
    default List<FurnitureEntry<TBlock>> asList() {
        var result = new ArrayList<FurnitureEntry<TBlock>>();
        uncolored().ifPresent(result::add);

        for(var color : DyeColor.VALUES) {
            result.add(pick(color));
        }

        return result;
    }

    @Override
    default void forEach(Consumer<FurnitureEntry<TBlock>> consumer) {
        uncolored().ifPresent(consumer);

        for(var color : DyeColor.VALUES) {
            consumer.accept(pick(color));
        }
    }

    @Override
    default <U> Group<U> map(Function<FurnitureEntry<TBlock>, U> mapper) {
        var result = new ArrayList<U>();
        uncolored().map(mapper).ifPresent(result::add);

        for(var color : DyeColor.VALUES) {
            result.add(mapper.apply(pick(color)));
        }

        return new GenericGroup<>(result);
    }

    static <TBlock extends Block & IFurnitureBlock> FurnitureEntry<TBlock> getDefault(DyeableFurniture<TBlock> dyeable) {
        return dyeable.uncolored().orElseGet(() -> dyeable.pick(DyeColor.WHITE));
    }
}
