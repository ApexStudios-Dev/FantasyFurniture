package dev.apexstudios.fantasyfurniture.block;

import dev.apexstudios.fantasyfurniture.data.FurnitureDataMaps;
import java.util.Optional;
import net.minecraft.Optionull;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.util.BlockRelocability;
import org.jspecify.annotations.Nullable;

public class BaseFurnitureBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    public BaseFurnitureBlock(Properties properties) {
        super(properties);

        registerDefaultState(defaultBlockState().setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(WATERLOGGED);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        var blockState = super.getStateForPlacement(context);

        if(blockState == null) {
            return null;
        }

        var isWater = context.getLevel().getFluidState(context.getClickedPos()).isSourceOfType(Fluids.WATER);
        return blockState.setValue(WATERLOGGED, isWater);
    }

    @Override
    protected BlockState updateShape(BlockState blockState, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction directionToNeighbour, BlockPos neighbourPos, BlockState neighbourBlockState, RandomSource random) {
        if(blockState.getValue(WATERLOGGED)) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }

        return super.updateShape(blockState, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourBlockState, random);
    }

    @Override
    protected FluidState getFluidState(BlockState blockState) {
        if(blockState.getValue(WATERLOGGED)) {
            return Fluids.WATER.getSource();
        }

        return super.getFluidState(blockState);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState blockState) {
        return new FurnitureBlockEntity(pos, blockState);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState blockState, Player player) {
        var blockEntity = FurnitureBlockHelper.getBlockEntity(level, pos);

        if(blockEntity != null) {
            var masterPos = blockEntity.getMasterPos();
            var masterBlockState = masterPos.equals(pos) ? blockState : level.getBlockState(masterPos);
            FurnitureBlockHelper.destroyAllCells(level, masterPos, masterBlockState, blockEntity.getFacing(), !player.isCreative());
        }

        return super.playerWillDestroy(level, pos, blockState, player);
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState blockState, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        var blockEntity = FurnitureBlockHelper.getBlockEntity(level, pos);

        var masterPos = Optionull.mapOrDefault(blockEntity, FurnitureBlockEntity::getMasterPos, pos);
        var masterBlockState = masterPos.equals(pos) ? blockState : level.getBlockState(masterPos);
        FurnitureBlockHelper.destroyAllCells(level, masterPos, masterBlockState, !movedByPiston);

        super.affectNeighborsAfterRemoval(blockState, level, pos, movedByPiston);
    }

    @Override
    protected VoxelShape getShape(BlockState blockState, BlockGetter level, BlockPos pos, CollisionContext context) {
        var blockEntity = FurnitureBlockHelper.getBlockEntity(level, pos);

        if(blockEntity == null) {
            return Shapes.block();
        }

        var masterPos = blockEntity.getMasterPos();
        var masterBlockState = level.getBlockState(masterPos);
        return FurnitureDataMaps.getOutlineShape(masterBlockState.getBlock(), blockEntity.getLocalOffset(), FurnitureBlockHelper.getFacing(level, masterPos));
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState blockState, BlockGetter level, BlockPos pos, CollisionContext context) {
        var blockEntity = FurnitureBlockHelper.getBlockEntity(level, pos);

        if(blockEntity == null) {
            return Shapes.block();
        }

        var masterPos = blockEntity.getMasterPos();
        var masterBlockState = level.getBlockState(masterPos);
        return FurnitureDataMaps.getCollisionShape(masterBlockState.getBlock(), blockEntity.getLocalOffset(), FurnitureBlockHelper.getFacing(level, masterPos));
    }

    @Override
    public Optional<ResourceKey<BlockSoundSet>> getSounds(BlockState blockState, LevelReader level, BlockPos pos, @Nullable Entity entity) {
        var blockEntity = FurnitureBlockHelper.getBlockEntity(level, pos);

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

    @Override
    protected float getDestroyProgress(BlockState blockState, Player player, BlockGetter level, BlockPos pos) {
        var blockEntity = FurnitureBlockHelper.getBlockEntity(level, pos);

        if(blockEntity != null) {
            var masterPos = blockEntity.getMasterPos();

            if(!masterPos.equals(pos)) {
                return level.getBlockState(masterPos).getDestroyProgress(player, level, masterPos);
            }
        }

        return super.getDestroyProgress(blockState, player, level, pos);
    }

    @Override
    public float getExplosionResistance(BlockState blockState, BlockGetter level, BlockPos pos, Explosion explosion) {
        var blockEntity = FurnitureBlockHelper.getBlockEntity(level, pos);

        if(blockEntity != null) {
            var masterPos = blockEntity.getMasterPos();

            if(!masterPos.equals(pos)) {
                return level.getBlockState(masterPos).getExplosionResistance(level, masterPos, explosion);
            }
        }

        return super.getExplosionResistance(blockState, level, pos, explosion);
    }

    @Override
    public int getLightEmission(BlockState blockState, BlockGetter level, BlockPos pos) {
        var blockEntity = FurnitureBlockHelper.getBlockEntity(level, pos);

        if(blockEntity == null) {
            return super.getLightEmission(blockState, level, pos);
        }

        var masterPos = blockEntity.getMasterPos();
        var masterBlockState = masterPos.equals(pos) ? blockState : level.getBlockState(masterPos);
        var furniture = FurnitureDataMaps.get(masterBlockState);

        if(furniture != null && !furniture.isLitCell(blockEntity.getLocalOffset())) {
            return 0;
        }

        return super.getLightEmission(masterBlockState, level, masterPos);
    }
}
