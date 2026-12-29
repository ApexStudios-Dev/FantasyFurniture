package dev.apexstudios.fantasyfurniture.block;

import dev.apexstudios.fantasyfurniture.FurnitureRegistry;
import dev.apexstudios.fantasyfurniture.data.FurnitureDataMaps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public interface FurnitureBlockHelper {
    static Direction getFacing(BlockState blockState) {
        if(blockState.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            return blockState.getValue(BlockStateProperties.HORIZONTAL_FACING);
        }

        if(blockState.hasProperty(BlockStateProperties.FACING)) {
            var facing = blockState.getValue(BlockStateProperties.FACING);
            return facing.getAxis().isHorizontal() ? facing : Direction.NORTH;
        }

        return Direction.NORTH;
    }

    static BlockPos rotateOffset(BlockPos local, Direction facing) {
        return switch(facing) {
            case EAST -> new BlockPos(-local.getZ(), local.getY(), local.getX());
            case SOUTH -> new BlockPos(-local.getX(), local.getY(), -local.getZ());
            case WEST -> new BlockPos(local.getZ(), local.getY(), -local.getX());
            default -> local;
        };
    }

    static boolean canPlaceAll(Block block, BlockPlaceContext context, Direction facing) {
        var level = context.getLevel();
        var origin = context.getClickedPos();

        for(var cell : FurnitureDataMaps.getCells(block)) {
            var targetPos = origin.offset(rotateOffset(cell, facing));

            if(!level.isInWorldBounds(targetPos)) {
                return false;
            }

            if(!targetPos.equals(origin) && !level.getBlockState(targetPos).canBeReplaced(context)) {
                return false;
            }
        }

        return true;
    }

    static void destroyAllCells(Level level, BlockPos masterPos, BlockState masterBlockState, boolean dropItems) {
        var furniture = FurnitureDataMaps.get(masterBlockState);
        var facing = getFacing(masterBlockState);

        if(furniture != null) {
            for(var cell : FurnitureDataMaps.getCells(masterBlockState.getBlock())) {
                if(cell.equals(BlockPos.ZERO)) {
                    continue;
                }

                var partPos = masterPos.offset(rotateOffset(cell, facing));

                if(level.getBlockState(partPos).is(FurnitureRegistry.PART_BLOCK)) {
                    level.setBlock(partPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
                }
            }
        }

        if(!level.isClientSide() && level.getBlockState(masterPos).is(masterBlockState.getBlock())) {
            level.destroyBlock(masterPos, dropItems);
        }
    }
}
