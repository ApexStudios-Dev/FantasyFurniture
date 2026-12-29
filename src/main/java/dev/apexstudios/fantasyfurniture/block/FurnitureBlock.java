package dev.apexstudios.fantasyfurniture.block;

import dev.apexstudios.fantasyfurniture.FurnitureRegistry;
import dev.apexstudios.fantasyfurniture.data.FurnitureDataMaps;
import dev.apexstudios.fantasyfurniture.data.FurnitureDefinition;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public class FurnitureBlock extends BaseFurnitureBlock {
    public FurnitureBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        var blockState = super.getStateForPlacement(context);

        if(blockState == null) {
            return null;
        }

        if(!FurnitureBlockHelper.canPlaceAll(this, context, FurnitureBlockHelper.getFacing(blockState))) {
            return null;
        }

        return blockState;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState blockState, @Nullable LivingEntity by, ItemStack itemStack) {
        super.setPlacedBy(level, pos, blockState, by, itemStack);

        if(level.isClientSide()) {
            return;
        }

        if(level.getBlockEntity(pos) instanceof FurnitureBlockEntity blockEntity) {
            blockEntity.setup(pos, BlockPos.ZERO);
        }

        var furniture = FurnitureDataMaps.get(blockState);

        if(furniture == null) {
            return;
        }

        var facing = FurnitureBlockHelper.getFacing(blockState);
        var partBlockState = FurnitureRegistry.PART_BLOCK.value().defaultBlockState();

        for(var cell : FurnitureDataMaps.getCells(this)) {
            if(cell.equals(BlockPos.ZERO)) {
                continue;
            }

            var partPos = pos.offset(FurnitureBlockHelper.rotateOffset(cell, facing));
            level.setBlockAndUpdate(partPos, partBlockState);

            if(level.getBlockEntity(partPos) instanceof FurnitureBlockEntity blockEntity) {
                blockEntity.setup(pos, cell);
            }
        }
    }

    @Override
    public Optional<ResourceKey<BlockSoundSet>> getSounds(BlockState blockState, LevelReader level, BlockPos pos, @Nullable Entity entity) {
        return Optional.ofNullable(FurnitureDataMaps.get(blockState))
                .flatMap(FurnitureDefinition::soundSet)
                .or(() -> super.getSounds(blockState, level, pos, entity));
    }
}
