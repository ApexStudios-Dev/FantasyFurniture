package dev.apexstudios.fantasyfurniture.block;

import dev.apexstudios.apexcore.api.multiblock.IMultiBlock;
import dev.apexstudios.apexcore.api.multiblock.MultiBlockInfo;
import dev.apexstudios.apexcore.api.multiblock.MultiBlockPositionTransformer;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

public interface FurnitureMultiBlockInfos {
    MultiBlockInfo BED_DOUBLE = builder()
            .with(-1, 0, 0)
            .with(0, 0, -1)
            .with(-1, 0, -1)
            .rotating(MultiBlockPositionTransformer.facing(BedBlock.FACING))
            .modifying((blockState, index) -> blockState.setValue(BedBlock.PART, index == IMultiBlock.MULTI_BLOCK_ORIGIN_INDEX || index == 1 ? BedPart.FOOT : BedPart.HEAD))
            .build();

    MultiBlockInfo BED_SINGLE = builder()
            .with(0, 0, -1)
            .rotating(MultiBlockPositionTransformer.facing(BedBlock.FACING))
            .modifying((blockState, index) -> blockState.setValue(BedBlock.PART, index == IMultiBlock.MULTI_BLOCK_ORIGIN_INDEX ? BedPart.FOOT : BedPart.HEAD))
            .build();

    MultiBlockInfo DOOR = builder()
            .with(0, 1, 0)
            .rotating(MultiBlockPositionTransformer.facing(DoorBlock.FACING))
            .modifying((blockState, index) -> blockState.setValue(DoorBlock.HALF, index == IMultiBlock.MULTI_BLOCK_ORIGIN_INDEX ? DoubleBlockHalf.LOWER : DoubleBlockHalf.UPPER))
            .build();

    MultiBlockInfo WIDE_X = builder()
            .with(-1, 0, 0)
            .build();

    MultiBlockInfo BOOKSHELF = builder()
            .with(-1, 0, 0)
            .with(0, 1, 0)
            .with(-1, 1, 0)
            .build();

    MultiBlockInfo TALL = builder()
            .with(0, 1, 0)
            .build();

    MultiBlockInfo WARDROBE = builder()
            .with(-1, 0, 0)
            .with(0, 1, 0)
            .with(0, 2, 0)
            .with(-1, 1, 0)
            .with(-1, 2, 0)
            .build();

    static MultiBlockInfo.Builder builder() {
        return MultiBlockInfo.builder();
    }
}
