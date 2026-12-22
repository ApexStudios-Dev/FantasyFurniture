package dev.apexstudios.fantasyfurniture.registry.dye;

import dev.apexstudios.fantasyfurniture.registry.FurnitureEntry;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.jspecify.annotations.Nullable;

public record BlockStateDyeable<TBlock extends Block>(
        EnumProperty<DyeColor> property,
        FurnitureEntry<TBlock> entry
) implements DyeableFurniture<TBlock> {
    @Override
    public FurnitureEntry<TBlock> pick(DyeColor color) {
        return entry;
    }

    @Override
    public Optional<FurnitureEntry<TBlock>> uncolored() {
        return Optional.empty();
    }

    @Override
    public BlockState nextBlockState(BlockState currentBlockState, ItemStack heldItemStack) {
        var targetColor = DyeColor.getColor(heldItemStack);

        if(targetColor == null) {
            return currentBlockState;
        }

        return currentBlockState.setValue(property, targetColor);
    }

    @Override
    public boolean shouldKeepBlockEntity(BlockState oldBlockState) {
        return oldBlockState.is(entry.block());
    }

    @Override
    public void forEachWithColor(BiConsumer<@Nullable DyeColor, FurnitureEntry<TBlock>> action) {
        action.accept(null, entry);
    }

    @Override
    public void forEach(Consumer<FurnitureEntry<TBlock>> consumer) {
        consumer.accept(entry);
    }
}
