package dev.apexstudios.fantasyfurniture.registry.dye;

import dev.apexstudios.fantasyfurniture.block.IFurnitureBlock;
import dev.apexstudios.fantasyfurniture.registry.FurnitureEntry;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.util.CommonColors;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ColorCollection;
import net.minecraft.world.level.block.Group;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public record PerBlockDyeable<TBlock extends Block & IFurnitureBlock>(
        @Nullable FurnitureEntry<TBlock> uncoloredEntry,
        ColorCollection<FurnitureEntry<TBlock>> colored
) implements DyeableFurniture<TBlock> {
    @Override
    public FurnitureEntry<TBlock> pick(DyeColor color) {
        return colored.pick(color);
    }

    @Override
    public Optional<FurnitureEntry<TBlock>> uncolored() {
        return Optional.ofNullable(uncoloredEntry);
    }

    @Override
    public boolean shouldKeepBlockEntity(BlockState oldBlockState) {
        if(uncoloredEntry != null && oldBlockState.is(uncoloredEntry.block())) {
            return true;
        }

        for(var entry : colored.asList()) {
            if(oldBlockState.is(entry.block())) {
                return true;
            }
        }

        return false;
    }

    @Override
    public ColorCollection<FurnitureEntry<TBlock>> asColorCollection() {
        return colored;
    }

    @Override
    public List<FurnitureEntry<TBlock>> asList() {
        if(uncoloredEntry == null) {
            return colored.asList();
        }

        return DyeableFurniture.super.asList();
    }

    @Override
    public <U> Group<U> map(Function<FurnitureEntry<TBlock>, U> mapper) {
        if(uncoloredEntry == null) {
            return colored.map(mapper);
        }

        return DyeableFurniture.super.map(mapper);
    }

    @Override
    public int getTintColor(BlockState blockState) {
        if(uncoloredEntry != null && blockState.is(uncoloredEntry.block())) {
            return CommonColors.WHITE;
        }

        for(var color : DyeColor.VALUES) {
            if(blockState.is(colored.pick(color).block())) {
                return CommonColors.TEXTURE_TINT_COLORS.pick(color);
            }
        }

        return CommonColors.WHITE;
    }
}
