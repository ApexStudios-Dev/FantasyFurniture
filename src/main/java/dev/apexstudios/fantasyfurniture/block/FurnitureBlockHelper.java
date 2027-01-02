package dev.apexstudios.fantasyfurniture.block;

import dev.apexstudios.fantasyfurniture.FurnitureRegistry;
import dev.apexstudios.fantasyfurniture.data.FurnitureDefinition;
import dev.apexstudios.fantasyfurniture.data.FurnitureModelData;
import dev.apexstudios.fantasyfurniture.data.PlacementRotation;
import net.minecraft.Optionull;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public interface FurnitureBlockHelper {
    static @Nullable FurnitureBlockEntity getBlockEntity(BlockGetter level, BlockPos pos) {
        if(level.getBlockEntity(pos) instanceof FurnitureBlockEntity blockEntity) {
            return blockEntity;
        }

        return null;
    }

    static Direction getFacing(BlockGetter level, BlockPos pos) {
        return Optionull.mapOrDefault(getBlockEntity(level, pos), FurnitureBlockEntity::getFacing, Direction.NORTH);
    }

    static Direction getPlacementFacing(BlockState blockState, BlockPlaceContext context) {
        var mode = Optionull.mapOrDefault(blockState.getData(FurnitureRegistry.DATA_MAP), FurnitureDefinition::placementRotation, PlacementRotation.NONE);
        return mode.resolveFacing(context);
    }

    static BlockPos rotateOffset(BlockPos local, Direction facing) {
        return switch(facing) {
            case EAST -> new BlockPos(-local.getZ(), local.getY(), local.getX());
            case SOUTH -> new BlockPos(-local.getX(), local.getY(), -local.getZ());
            case WEST -> new BlockPos(local.getZ(), local.getY(), -local.getX());
            default -> local;
        };
    }

    static boolean canPlaceAll(BlockState blockState, BlockPlaceContext context, Direction facing) {
        var level = context.getLevel();
        var origin = context.getClickedPos();
        var modelId = FurnitureBase.resolveModelId(level, origin, blockState);

        if(modelId == null) {
            return false;
        }

        for(var cell : FurnitureModelData.getCells(modelId)) {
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

    static void destroyAllCells(Level level, BlockPos sourcePos, BlockPos masterPos, BlockState masterBlockState, Direction facing, boolean dropItems) {
        var modelId = FurnitureBase.resolveModelId(level, masterPos, masterBlockState);

        if(modelId != null) {
            for(var cell : FurnitureModelData.getCells(modelId)) {
                if(cell.equals(BlockPos.ZERO)) {
                    continue;
                }

                var partPos = masterPos.offset(rotateOffset(cell, facing));

                if(partPos.equals(sourcePos)) {
                    continue;
                }

                var partBlockState = level.getBlockState(partPos);

                if(partBlockState.is(FurnitureRegistry.PART_BLOCK)) {
                    level.setBlock(partPos, partBlockState.getFluidState().createLegacyBlock(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
                }
            }
        }

        if(!level.isClientSide() && level.getBlockState(masterPos).is(masterBlockState.getBlock())) {
            level.destroyBlock(masterPos, dropItems);
        }
    }

    static void destroyAllCells(Level level, BlockPos sourcePos, BlockPos masterPos, BlockState masterBlockState, boolean dropItems) {
        destroyAllCells(level, sourcePos, masterPos, masterBlockState, getFacing(level, masterPos), dropItems);
    }

    static Vec3 blockBenchToWorld(BlockPos origin, Vec3 pixelPosition, Direction facing) {
        var nx = (pixelPosition.x() + .25D) / 16D - .5D;
        var ny = (pixelPosition.y() + 1.75D) / 16D;
        var nz = (pixelPosition.z() + .25D) / 16D - .5D;

        var local = switch(facing) {
            case EAST -> new Vec3(-nz + .5D, ny, nx + .5D);
            case SOUTH -> new Vec3(-nx + .5D, ny, -nz + .5D);
            case WEST -> new Vec3(nz + .5D, ny, -nx + .5D);
            default -> new Vec3(nx + .5D, ny, nz + .5D);
        };

        return local.add(origin.getX(), origin.getY(), origin.getZ());
    }

    static boolean isSameFurniture(BlockGetter level, BlockPos posA, BlockPos posB) {
        if(posA.equals(posB)) {
            return true;
        }

        var blockEntityA = getBlockEntity(level, posA);
        var blockEntityB = getBlockEntity(level, posB);

        if(blockEntityA == null || blockEntityB == null) {
            return false;
        }

        return blockEntityA.getMasterPos().equals(blockEntityB.getMasterPos());
    }
}
