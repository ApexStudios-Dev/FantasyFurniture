package dev.apexstudios.fantasyfurniture.block;

import dev.apexstudios.fantasyfurniture.data.FurnitureDataMaps;
import java.util.Optional;
import net.minecraft.Optionull;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.util.BlockRelocability;
import org.jspecify.annotations.Nullable;

public class BaseFurnitureBlock extends BaseEntityBlock {
    public BaseFurnitureBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState blockState) {
        return new FurnitureBlockEntity(pos, blockState);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState blockState, Player player) {
        var blockEntity = getFurnitureBlockEntity(level, pos);

        var masterPos = Optionull.mapOrDefault(blockEntity, FurnitureBlockEntity::getMasterPos, pos);

        if(!masterPos.equals(pos)) {
            var masterBlockState = level.getBlockState(masterPos);
            FurnitureBlockHelper.destroyAllCells(level, masterPos, masterBlockState, !player.isCreative());
        }

        return super.playerWillDestroy(level, pos, blockState, player);
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState blockState, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        var blockEntity = getFurnitureBlockEntity(level, pos);

        var masterPos = Optionull.mapOrDefault(blockEntity, FurnitureBlockEntity::getMasterPos, pos);
        var masterBlockState = masterPos.equals(pos) ? blockState : level.getBlockState(masterPos);
        FurnitureBlockHelper.destroyAllCells(level, masterPos, masterBlockState, !movedByPiston);

        super.affectNeighborsAfterRemoval(blockState, level, pos, movedByPiston);
    }

    @Override
    protected VoxelShape getShape(BlockState blockState, BlockGetter level, BlockPos pos, CollisionContext context) {
        var blockEntity = getFurnitureBlockEntity(level, pos);

        if(blockEntity == null) {
            return Shapes.block();
        }

        var masterBlockState = level.getBlockState(blockEntity.getMasterPos());
        return FurnitureDataMaps.getOutlineShape(masterBlockState.getBlock(), blockEntity.getLocalOffset(), FurnitureBlockHelper.getFacing(masterBlockState));
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState blockState, BlockGetter level, BlockPos pos, CollisionContext context) {
        var blockEntity = getFurnitureBlockEntity(level, pos);

        if(blockEntity == null) {
            return Shapes.block();
        }

        var masterBlockState = level.getBlockState(blockEntity.getMasterPos());
        return FurnitureDataMaps.getCollisionShape(masterBlockState.getBlock(), blockEntity.getLocalOffset(), FurnitureBlockHelper.getFacing(masterBlockState));
    }

    @Override
    public Optional<ResourceKey<BlockSoundSet>> getSounds(BlockState blockState, LevelReader level, BlockPos pos, @Nullable Entity entity) {
        var blockEntity = getFurnitureBlockEntity(level, pos);

        if(blockEntity == null) {
            return super.getSounds(blockState, level, pos, entity);
        }

        var masterPos = blockEntity.getMasterPos();

        if(masterPos.equals(pos)) {
            return super.getSounds(blockState, level, pos, entity);
        }

        return level.getBlockState(masterPos).getSoundsKey(level, masterPos, entity);
    }

    @Override
    public @Nullable PushReaction getPistonPushReaction(BlockState blockState) {
        if(FurnitureDataMaps.getCells(this).size() > 1) {
            return PushReaction.IMMOVEABLE;
        }

        return super.getPistonPushReaction(blockState);
    }

    @Override
    public BlockRelocability getRelocability(LevelReader level, BlockPos pos, BlockState blockState) {
        if(FurnitureDataMaps.getCells(this).size() > 1) {
            return BlockRelocability.No.INSTANCE;
        }

        return super.getRelocability(level, pos, blockState);
    }

    protected static @Nullable FurnitureBlockEntity getFurnitureBlockEntity(BlockGetter level, BlockPos pos) {
        if(level.getBlockEntity(pos) instanceof FurnitureBlockEntity blockEntity) {
            return blockEntity;
        }

        return null;
    }
}
