package dev.apexstudios.fantasyfurniture.block;

import dev.apexstudios.fantasyfurniture.FurnitureRegistry;
import dev.apexstudios.fantasyfurniture.data.FurnitureDataMaps;
import dev.apexstudios.fantasyfurniture.data.FurnitureDefinition;
import dev.apexstudios.fantasyfurniture.data.PlacementRotation;
import java.util.Optional;
import net.minecraft.Optionull;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.LevelEvent;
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
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.extensions.IBlockExtension;
import net.neoforged.neoforge.common.util.BlockRelocability;
import net.neoforged.neoforge.event.EventHooks;
import org.jspecify.annotations.Nullable;

public interface FurnitureBase extends EntityBlock, SimpleWaterloggedBlock, IBlockExtension {
    BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    @Override
    default BlockEntity newBlockEntity(BlockPos pos, BlockState blockState) {
        return new FurnitureBlockEntity(pos, blockState);
    }

    @Override
    default PushReaction getPistonPushReaction(BlockState blockState) {
        return PushReaction.IMMOVEABLE;
    }

    @Override
    default BlockRelocability getRelocability(LevelReader level, BlockPos pos, BlockState blockState) {
        return BlockRelocability.No.INSTANCE;
    }

    @Override
    default Optional<ResourceKey<BlockSoundSet>> getSounds(BlockState blockState, LevelReader level, BlockPos pos, @Nullable Entity entity) {
        var blockEntity = FurnitureBlockHelper.getBlockEntity(level, pos);

        if(blockEntity == null) {
            return Optional.empty();
        }

        var masterPos = blockEntity.getMasterPos();
        var masterBlockState = masterPos.equals(pos) ? blockState : level.getBlockState(masterPos);

        return IBlockExtension.super.getSounds(masterBlockState, level, masterPos, entity);
    }

    @Override
    default float getExplosionResistance(BlockState blockState, BlockGetter level, BlockPos pos, Explosion explosion) {
        var blockEntity = FurnitureBlockHelper.getBlockEntity(level, pos);

        if(blockEntity == null) {
            return 0F;
        }

        var masterPos = blockEntity.getMasterPos();
        var masterBlockState = masterPos.equals(pos) ? blockState : level.getBlockState(masterPos);

        return IBlockExtension.super.getExplosionResistance(masterBlockState, level, masterPos, explosion);
    }

    @Override
    default int getLightEmission(BlockState blockState, BlockGetter level, BlockPos pos) {
        var blockEntity = FurnitureBlockHelper.getBlockEntity(level, pos);

        if(blockEntity == null) {
            return 0;
        }

        var masterPos = blockEntity.getMasterPos();
        var masterBlockState = masterPos.equals(pos) ? blockState : level.getBlockState(masterPos);
        var furniture = FurnitureDataMaps.get(masterBlockState);

        if(furniture == null || furniture.isLitCell(blockEntity.getLocalOffset())) {
            return IBlockExtension.super.getLightEmission(masterBlockState, level, masterPos);
        }

        return 0;
    }

    @Override
    default ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState blockState, boolean includeData, Player player) {
        var blockEntity = FurnitureBlockHelper.getBlockEntity(level, pos);

        if(blockEntity == null) {
            return ItemStack.EMPTY;
        }

        var masterPos = blockEntity.getMasterPos();
        var masterBlockState = masterPos.equals(pos) ? blockState : level.getBlockState(masterPos);

        return IBlockExtension.super.getCloneItemStack(level, masterPos, masterBlockState, includeData, player);
    }

    static BlockState registerDefaultBlockState(BlockState blockState) {
        return blockState.setValue(WATERLOGGED, false);
    }

    static void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WATERLOGGED);
    }

    static void updateShape(BlockState blockState, LevelReader level, ScheduledTickAccess ticks, BlockPos pos) {
        if(blockState.getValue(WATERLOGGED)) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
    }

    static @Nullable BlockState getStateForPlacement(BlockPlaceContext context, BlockState blockState) {
        var block = blockState.getBlock();
        var facing = FurnitureBlockHelper.getPlacementFacing(block, context);

        if(!FurnitureBlockHelper.canPlaceAll(block, context, facing)) {
            return null;
        }

        var isWater = context.getLevel().getFluidState(context.getClickedPos()).isSourceOfType(Fluids.WATER);
        return blockState.setValue(WATERLOGGED, isWater);
    }

    static FluidState getFluidState(BlockState blockState) {
        if(blockState.getValue(WATERLOGGED)) {
            return Fluids.WATER.getSource();
        }

        return Fluids.EMPTY.defaultFluidState();
    }

    static void playerWillDestroy(Level level, BlockPos pos, BlockState blockState, Player player) {
        var blockEntity = FurnitureBlockHelper.getBlockEntity(level, pos);

        if(blockEntity == null) {
            return;
        }

        var masterPos = blockEntity.getMasterPos();
        var masterBlockState = masterPos.equals(pos) ? blockState : level.getBlockState(masterPos);
        FurnitureBlockHelper.destroyAllCells(level, pos, masterPos, masterBlockState, blockEntity.getFacing(), !player.isCreative());
    }

    static void affectNeighborsAfterRemoval(BlockState blockState, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        var blockEntity = FurnitureBlockHelper.getBlockEntity(level, pos);

        var masterPos = Optionull.mapOrDefault(blockEntity, FurnitureBlockEntity::getMasterPos, pos);
        var masterBlockState = masterPos.equals(pos) ? blockState : level.getBlockState(masterPos);
        FurnitureBlockHelper.destroyAllCells(level, pos, masterPos, masterBlockState, !movedByPiston);
    }

    static VoxelShape getShape(BlockGetter level, BlockPos pos, BlockState blockState, CollisionContext context, boolean outline) {
        var blockEntity = FurnitureBlockHelper.getBlockEntity(level, pos);

        if(blockEntity == null) {
            var facing = Direction.NORTH;
            var furniture = FurnitureDataMaps.get(blockState);

            if(furniture != null && context instanceof EntityCollisionContext entityContext) {
                facing = furniture.placementRotation().resolveFacing(entityContext.getEntity());
            }

            return FurnitureDataMaps.getShape(blockState.getBlock(), BlockPos.ZERO, facing, outline);
        }

        var masterPos = blockEntity.getMasterPos();
        var masterBlockState = masterPos.equals(pos) ? blockState : level.getBlockState(masterPos);

        return FurnitureDataMaps.getShape(masterBlockState.getBlock(), blockEntity.getLocalOffset(), blockEntity.getFacing(), outline);
    }

    static float getDestroyProgress(BlockState blockState, Player player, BlockGetter level, BlockPos pos) {
        var blockEntity = FurnitureBlockHelper.getBlockEntity(level, pos);

        if(blockEntity == null) {
            return Block.INSTANT;
        }

        var masterPos = blockEntity.getMasterPos();
        var masterBlockState = masterPos.equals(pos) ? blockState : level.getBlockState(masterPos);

        var destroySpeed = masterBlockState.getDestroySpeed(level, masterPos);

        if(destroySpeed == Block.INDESTRUCTIBLE) {
            return Block.INSTANT;
        }

        var modifier = EventHooks.doPlayerHarvestCheck(player, masterBlockState, level, masterPos) ? 30 : 100;
        return player.getDestroySpeed(masterBlockState, masterPos) / destroySpeed / modifier;
    }

    static void setPlacedBy(Level level, BlockPos pos, BlockState blockState, @Nullable LivingEntity by, ItemStack itemStack) {
        if(blockState.is(FurnitureRegistry.PART_BLOCK)) {
            return;
        }

        var block = blockState.getBlock();
        var furniture = FurnitureDataMaps.get(block);
        var facing = Optionull.mapOrDefault(furniture, FurnitureDefinition::placementRotation, PlacementRotation.NONE)
                .resolveFacing(by);

        if(level.getBlockEntity(pos) instanceof FurnitureBlockEntity blockEntity) {
            blockEntity.setup(pos, BlockPos.ZERO, facing);
        }

        if(level.isClientSide() || furniture == null) {
            return;
        }

        var partBlockState = FurnitureRegistry.PART_BLOCK.value().defaultBlockState();

        for(var cell : FurnitureDataMaps.getCells(block)) {
            if(cell.equals(BlockPos.ZERO)) {
                continue;
            }

            var partPos = pos.offset(FurnitureBlockHelper.rotateOffset(cell, facing));
            var isWater = level.getFluidState(partPos).isSourceOfType(Fluids.WATER);
            level.setBlockAndUpdate(partPos, partBlockState.setValue(WATERLOGGED, isWater));

            if(level.getBlockEntity(partPos) instanceof FurnitureBlockEntity blockEntity) {
                blockEntity.setup(pos, cell, facing);
            }
        }
    }

    static void animateTick(BlockState blockState, Level level, BlockPos pos, RandomSource random) {
        if(blockState.is(FurnitureRegistry.PART_BLOCK)) {
            if(!isValid(level, pos)) {
                level.addParticle(
                        new BlockParticleOption(ParticleTypes.BLOCK_MARKER, Blocks.BARRIER.defaultBlockState()),
                        pos.getX() + .5D,
                        pos.getY() + .5D,
                        pos.getZ() + .5D,
                        0D, 0D, 0D
                );
            }

            return;
        }

        var furniture = FurnitureDataMaps.get(blockState);

        if(furniture == null || furniture.particles().isEmpty()) {
            return;
        }

        if(blockState.hasProperty(BlockStateProperties.LIT) && !blockState.getValue(BlockStateProperties.LIT)) {
            return;
        }

        var facing = FurnitureBlockHelper.getFacing(level, pos);

        for(var emitter : furniture.particles()) {
            if(emitter.chance() < 1F && random.nextFloat() >= emitter.chance()) {
                continue;
            }

            var particlePos = FurnitureBlockHelper.blockBenchToWorld(pos, emitter.position(), facing);
            var velocity = emitter.velocity();

            level.addParticle(
                    emitter.particle(),
                    particlePos.x(),
                    particlePos.y(),
                    particlePos.z(),
                    velocity.x(),
                    velocity.y(),
                    velocity.z()
            );
        }
    }

    static boolean isValid(BlockGetter level, BlockPos pos) {
        var blockEntity = FurnitureBlockHelper.getBlockEntity(level, pos);

        if(blockEntity == null) {
            return false;
        }

        var masterPos = blockEntity.getMasterPos();

        if(masterPos.equals(pos)) {
            return false;
        }

        var masterBlockState = level.getBlockState(masterPos);

        if(!(masterBlockState.getBlock() instanceof FurnitureBase)) {
            return false;
        }

        return FurnitureDataMaps.get(masterBlockState) != null;
    }

    static void spawnDestroyByEntityParticles(Level level, @Nullable Entity entity, BlockPos pos, BlockState blockState) {
        var blockEntity = FurnitureBlockHelper.getBlockEntity(level, pos);
        var masterPos = Optionull.mapOrDefault(blockEntity, FurnitureBlockEntity::getMasterPos, pos);
        var facing = Optionull.mapOrDefault(blockEntity, FurnitureBlockEntity::getFacing, Direction.NORTH);
        var masterBlockState = masterPos.equals(pos) ? blockState : level.getBlockState(masterPos);

        if(!blockState.is(FurnitureRegistry.PART_BLOCK)) {
            level.levelEvent(entity, LevelEvent.PARTICLES_AND_SOUND_DESTROY_BLOCK, pos, Block.getId(blockState));
        }

        for(var cell : FurnitureDataMaps.getCells(masterBlockState.getBlock())) {
            var cellPos = masterPos.offset(FurnitureBlockHelper.rotateOffset(cell, facing));

            if(!cellPos.equals(pos) || blockState.is(FurnitureRegistry.PART_BLOCK)) {
                level.addDestroyBlockEffect(cellPos, masterBlockState);
            }
        }
    }
}
