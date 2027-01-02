package dev.apexstudios.fantasyfurniture.block;

import com.mojang.datafixers.util.Function3;
import dev.apexstudios.fantasyfurniture.FurnitureRegistry;
import dev.apexstudios.fantasyfurniture.data.FurnitureDefinition;
import dev.apexstudios.fantasyfurniture.data.FurnitureModelData;
import dev.apexstudios.fantasyfurniture.data.PlacementRotation;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import net.minecraft.Optionull;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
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
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.extensions.IBlockExtension;
import net.neoforged.neoforge.common.util.BlockRelocability;
import net.neoforged.neoforge.event.EventHooks;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public interface FurnitureBase extends EntityBlock, SimpleWaterloggedBlock, IBlockExtension {
    BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    default @Nullable Identifier getFurnitureModelId(BlockState blockState) {
        return Optionull.map(blockState.getData(FurnitureRegistry.DATA_MAP), FurnitureDefinition::model);
    }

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
        return fromMaster(
                level,
                pos,
                blockState,
                (masterPos, masterBlockState) -> IBlockExtension.super.getSounds(masterBlockState, level, masterPos, entity),
                Optional.empty()
        );
    }

    @Override
    default float getExplosionResistance(BlockState blockState, BlockGetter level, BlockPos pos, Explosion explosion) {
        return fromMaster(
                level,
                pos,
                blockState,
                (masterPos, masterBlockState) -> IBlockExtension.super.getExplosionResistance(masterBlockState, level, masterPos, explosion),
                0F
        );
    }

    @Override
    default boolean hasDynamicLightEmission(BlockState blockState) {
        return true;
    }

    @Override
    default int getLightEmission(BlockState blockState, BlockGetter level, BlockPos pos) {
        return fromMaster(
                level,
                pos,
                blockState,
                (masterPos, masterBlockState) -> IBlockExtension.super.getLightEmission(masterBlockState, level, masterPos),
                0
        );
    }

    @Override
    default ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState blockState, boolean includeData, Player player) {
        return fromMaster(
                level,
                pos,
                blockState,
                (masterPos, masterBlockState) -> IBlockExtension.super.getCloneItemStack(level, masterPos, masterBlockState, includeData, player),
                ItemStack.EMPTY
        );
    }

    @Override
    default MapColor getMapColor(BlockState blockState, BlockGetter level, BlockPos pos, MapColor defaultColor) {
        return fromMaster(
                level,
                pos,
                blockState,
                (masterPos, masterBlockState) -> IBlockExtension.super.getMapColor(masterBlockState, level, masterPos, defaultColor),
                defaultColor
        );
    }

    @Override
    default float getFriction(BlockState blockState, LevelReader level, BlockPos pos, @Nullable Entity entity) {
        return fromMaster(
                level,
                pos,
                blockState,
                (masterPos, masterBlockState) -> IBlockExtension.super.getFriction(masterBlockState, level, masterPos, entity),
                .6F
        );
    }

    @Override
    default boolean ignitedByLava(BlockState blockState, BlockGetter level, BlockPos pos, Direction direction) {
        return fromMaster(
                level,
                pos,
                blockState,
                (masterPos, masterBlockState) -> IBlockExtension.super.ignitedByLava(masterBlockState, level, masterPos, direction),
                false
        );
    }

    @Override
    default boolean isLadder(BlockState blockState, LevelReader level, BlockPos pos, LivingEntity entity) {
        return fromMaster(
                level,
                pos,
                blockState,
                (masterPos, masterBlockState) -> IBlockExtension.super.isLadder(masterBlockState, level, masterPos, entity),
                false
        );
    }

    @Override
    default boolean canHarvestBlock(BlockState blockState, BlockGetter level, BlockPos pos, Player player) {
        return fromMaster(
                level,
                pos,
                blockState,
                (masterPos, masterBlockState) -> IBlockExtension.super.canHarvestBlock(masterBlockState, level, masterPos, player),
                false
        );
    }

    @Override
    default Optional<ServerPlayer.RespawnPosAngle> getRespawnPosition(BlockState blockState, EntityType<?> type, LevelReader level, BlockPos pos, float orientation) {
        return fromMaster(
                level,
                pos,
                blockState,
                (masterPos, masterBlockState) -> IBlockExtension.super.getRespawnPosition(masterBlockState, type, level, masterPos, orientation),
                Optional.empty()
        );
    }

    @Override
    default float getEnchantPowerBonus(BlockState blockState, BlockGetter level, BlockPos pos) {
        return fromMaster(
                level,
                pos,
                blockState,
                (masterPos, masterBlockState) -> IBlockExtension.super.getEnchantPowerBonus(masterBlockState, level, masterPos),
                0F
        );
    }

    @Override
    default @Nullable PathType getBlockPathType(BlockState blockState, BlockGetter level, BlockPos pos, @Nullable Mob mob) {
        return fromMaster(
                level,
                pos,
                blockState,
                (masterPos, masterBlockState) -> IBlockExtension.super.getBlockPathType(masterBlockState, level, masterPos, mob),
                null
        );
    }

    @Override
    default @Nullable PathType getAdjacentBlockPathType(BlockState blockState, BlockGetter level, BlockPos pos, @Nullable Mob mob, PathType originalType) {
        return fromMaster(
                level,
                pos,
                blockState,
                (masterPos, masterBlockState) -> IBlockExtension.super.getAdjacentBlockPathType(masterBlockState, level, masterPos, mob, originalType),
                originalType
        );
    }

    @Override
    default boolean isFlammable(BlockState blockState, BlockGetter level, BlockPos pos, Direction direction) {
        return fromMaster(
                level,
                pos,
                blockState,
                (masterPos, masterBlockState) -> IBlockExtension.super.isFlammable(masterBlockState, level, masterPos, direction),
                false
        );
    }

    @Override
    default int getIgniteOdds(BlockState blockState, BlockGetter level, BlockPos pos, Direction direction) {
        return fromMaster(
                level,
                pos,
                blockState,
                (masterPos, masterBlockState) -> IBlockExtension.super.getIgniteOdds(masterBlockState, level, masterPos, direction),
                0
        );
    }

    @Override
    default int getBurnOdds(BlockState blockState, BlockGetter level, BlockPos pos, Direction direction) {
        return fromMaster(
                level,
                pos,
                blockState,
                (masterPos, masterBlockState) -> IBlockExtension.super.getBurnOdds(masterBlockState, level, masterPos, direction),
                0
        );
    }

    @Override
    default boolean isFireSource(BlockState blockState, LevelReader level, BlockPos pos, Direction direction) {
        return fromMaster(
                level,
                pos,
                blockState,
                (masterPos, masterBlockState) -> IBlockExtension.super.isFireSource(masterBlockState, level, masterPos, direction),
                false
        );
    }

    @Override
    default boolean canEntityDestroy(BlockState blockState, BlockGetter level, BlockPos pos, Entity entity) {
        return fromMaster(
                level,
                pos,
                blockState,
                (masterPos, masterBlockState) -> IBlockExtension.super.canEntityDestroy(masterBlockState, level, masterPos, entity),
                true
        );
    }

    @Override
    default boolean canDropFromExplosion(BlockState blockState, BlockGetter level, BlockPos pos, Explosion explosion) {
        return fromMaster(
                level,
                pos,
                blockState,
                (masterPos, masterBlockState) -> IBlockExtension.super.canDropFromExplosion(masterBlockState, level, masterPos, explosion),
                true
        );
    }

    @Override
    default boolean collisionExtendsVertically(BlockState blockState, BlockGetter level, BlockPos pos, Entity collidingEntity) {
        return fromMaster(
                level,
                pos,
                blockState,
                (masterPos, masterBlockState) -> IBlockExtension.super.collisionExtendsVertically(masterBlockState, level, masterPos, collidingEntity),
                false
        );
    }

    @Override
    default float getBounceRestitution(Level level, BlockPos pos, BlockState blockState, Entity entity) {
        return fromMaster(
                level,
                pos,
                blockState,
                (masterPos, masterBlockState) -> IBlockExtension.super.getBounceRestitution(level, masterPos, masterBlockState, entity),
                0F
        );
    }

    static BlockState registerDefaultBlockState(BlockState blockState) {
        return blockState.setValue(WATERLOGGED, false);
    }

    static void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WATERLOGGED);
    }

    static void updateShape(BlockState blockState, LevelReader level, ScheduledTickAccess ticks, BlockPos pos) {
        if(!isValid(level, pos, blockState)) {
            return;
        }

        if(blockState.getValue(WATERLOGGED)) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
    }

    static @Nullable BlockState getStateForPlacement(BlockPlaceContext context, BlockState blockState) {
        var facing = FurnitureBlockHelper.getPlacementFacing(blockState, context);

        var isWater = context.getLevel().getFluidState(context.getClickedPos()).isSourceOfType(Fluids.WATER);
        blockState = blockState.setValue(WATERLOGGED, isWater);

        if(!FurnitureBlockHelper.canPlaceAll(blockState, context, facing)) {
            return null;
        }

        return blockState;
    }

    static FluidState getFluidState(BlockState blockState) {
        if(blockState.getValue(WATERLOGGED)) {
            return Fluids.WATER.getSource();
        }

        return Fluids.EMPTY.defaultFluidState();
    }

    static void playerWillDestroy(Level level, BlockPos pos, BlockState blockState, Player player) {
        if(!isValid(level, pos, blockState)) {
            return;
        }

        var blockEntity = FurnitureBlockHelper.getBlockEntity(level, pos);

        if(blockEntity == null) {
            return;
        }

        var masterPos = blockEntity.getMasterPos();
        var masterBlockState = masterPos.equals(pos) ? blockState : level.getBlockState(masterPos);
        FurnitureBlockHelper.destroyAllCells(level, pos, masterPos, masterBlockState, blockEntity.getFacing(), !player.isCreative());
    }

    static void affectNeighborsAfterRemoval(BlockState blockState, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        if(!isValid(level, pos, blockState)) {
            return;
        }

        var blockEntity = FurnitureBlockHelper.getBlockEntity(level, pos);

        var masterPos = Optionull.mapOrDefault(blockEntity, FurnitureBlockEntity::getMasterPos, pos);
        var masterBlockState = masterPos.equals(pos) ? blockState : level.getBlockState(masterPos);
        FurnitureBlockHelper.destroyAllCells(level, pos, masterPos, masterBlockState, !movedByPiston);
    }

    static VoxelShape getShape(BlockGetter level, BlockPos pos, BlockState blockState, CollisionContext context, boolean outline) {
        return fromMaster(
                level,
                pos,
                blockState,
                (masterPos, masterBlockState, blockEntity) -> {
                    var modelId = resolveModelId(level, masterPos, masterBlockState);
                    return modelId == null ? Shapes.block() : FurnitureModelData.getShape(modelId, blockEntity.getLocalOffset(), blockEntity.getFacing(), outline);
                },
                () -> {
                    var facing = Direction.NORTH;
                    var furniture = blockState.getData(FurnitureRegistry.DATA_MAP);

                    if(furniture != null && context instanceof EntityCollisionContext entityContext) {
                        facing = furniture.placementRotation().resolveFacing(entityContext.getEntity());
                    }

                    var modelId = resolveModelId(level, pos, blockState);
                    return modelId == null ? Shapes.block() : FurnitureModelData.getShape(modelId, BlockPos.ZERO, facing, outline);
                }
        );
    }

    static float getDestroyProgress(BlockState blockState, Player player, BlockGetter level, BlockPos pos) {
        return fromMaster(
                level,
                pos,
                blockState,
                (masterPos, masterBlockState) -> {
                    var destroySpeed = masterBlockState.getDestroySpeed(level, masterPos);

                    if(destroySpeed == Block.INDESTRUCTIBLE) {
                        return Block.INSTANT;
                    }

                    var modifier = EventHooks.doPlayerHarvestCheck(player, masterBlockState, level, masterPos) ? 30 : 100;
                    return player.getDestroySpeed(masterBlockState, masterPos) / destroySpeed / modifier;
                },
                Block.INSTANT
        );
    }

    static void setPlacedBy(Level level, BlockPos pos, BlockState blockState, @Nullable LivingEntity by, ItemStack itemStack) {
        if(blockState.is(FurnitureRegistry.PART_BLOCK)) {
            return;
        }

        var furniture = blockState.getData(FurnitureRegistry.DATA_MAP);
        var facing = Optionull.mapOrDefault(furniture, FurnitureDefinition::placementRotation, PlacementRotation.NONE)
                .resolveFacing(by);

        if(level.getBlockEntity(pos) instanceof FurnitureBlockEntity blockEntity) {
            blockEntity.setup(pos, BlockPos.ZERO, facing);
        }

        var modelId = resolveModelId(level, pos, blockState);

        if(level.isClientSide() || modelId == null) {
            return;
        }

        var partBlockState = FurnitureRegistry.PART_BLOCK.value().defaultBlockState();

        for(var cell : FurnitureModelData.getCells(modelId)) {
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
            if(!isValid(level, pos, blockState)) {
                var blockEntity = FurnitureBlockHelper.getBlockEntity(level, pos);
                var masterPos = Optionull.mapOrDefault(blockEntity, FurnitureBlockEntity::getMasterPos, pos);
                var masterBlockState = masterPos.equals(pos) ? blockState : level.getBlockState(masterPos);

                level.addParticle(
                        new BlockParticleOption(ParticleTypes.BLOCK_MARKER, masterBlockState),
                        pos.getX() + .5D,
                        pos.getY() + .5D,
                        pos.getZ() + .5D,
                        0D, 0D, 0D
                );
            }

            return;
        }

        var furniture = blockState.getData(FurnitureRegistry.DATA_MAP);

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

    static boolean isValid(BlockGetter level, BlockPos pos, BlockState blockState) {
        return isValidMaster(level, pos, blockState) || isValidCell(level, pos, blockState);
    }

    static boolean isValidMaster(BlockGetter level, BlockPos pos, BlockState blockState) {
        if(blockState.is(FurnitureRegistry.PART_BLOCK)) {
            return false;
        }

        var blockEntity = FurnitureBlockHelper.getBlockEntity(level, pos);

        if(blockEntity == null) {
            return false;
        }

        return blockState.getData(FurnitureRegistry.DATA_MAP) != null;
    }

    static boolean isValidCell(BlockGetter level, BlockPos pos, BlockState blockState) {
        if(!blockState.is(FurnitureRegistry.PART_BLOCK)) {
            return false;
        }

        var blockEntity = FurnitureBlockHelper.getBlockEntity(level, pos);

        if(blockEntity == null) {
            return false;
        }

        var masterPos = blockEntity.getMasterPos();

        if(masterPos.equals(pos)) {
            return false;
        }

        var masterBlockState = level.getBlockState(masterPos);

        if(!isValidMaster(level, masterPos, masterBlockState)) {
            return false;
        }

        var modelId = resolveModelId(level, masterPos, masterBlockState);

        if(modelId == null) {
            return false;
        }

        var cells = FurnitureModelData.getCells(modelId);
        return cells.size() > 1 && cells.contains(blockEntity.getLocalOffset());
    }

    static void spawnDestroyByEntityParticles(Level level, @Nullable Entity entity, BlockPos pos, BlockState blockState) {
        var blockEntity = FurnitureBlockHelper.getBlockEntity(level, pos);
        var masterPos = Optionull.mapOrDefault(blockEntity, FurnitureBlockEntity::getMasterPos, pos);
        var facing = Optionull.mapOrDefault(blockEntity, FurnitureBlockEntity::getFacing, Direction.NORTH);
        var masterBlockState = masterPos.equals(pos) ? blockState : level.getBlockState(masterPos);

        if(!blockState.is(FurnitureRegistry.PART_BLOCK)) {
            level.levelEvent(entity, LevelEvent.PARTICLES_AND_SOUND_DESTROY_BLOCK, pos, Block.getId(blockState));
        }

        var modelId = resolveModelId(level, masterPos, masterBlockState);

        if(modelId == null) {
            return;
        }

        for(var cell : FurnitureModelData.getCells(modelId)) {
            var cellPos = masterPos.offset(FurnitureBlockHelper.rotateOffset(cell, facing));

            if(!cellPos.equals(pos) || blockState.is(FurnitureRegistry.PART_BLOCK)) {
                level.addDestroyBlockEffect(cellPos, masterBlockState);
            }
        }
    }

    static <T extends @Nullable Object> T fromMaster(BlockGetter level, BlockPos pos, BlockState blockState, BiFunction<BlockPos, BlockState, T> masterGetter, T defaultValue) {
        if(!isValid(level, pos, blockState)) {
            return defaultValue;
        }

        var blockEntity = FurnitureBlockHelper.getBlockEntity(level, pos);

        if(blockEntity == null) {
            return defaultValue;
        }

        var masterPos = blockEntity.getMasterPos();
        var masterBlockState = masterPos.equals(pos) ? blockState : level.getBlockState(masterPos);

        return masterGetter.apply(masterPos, masterBlockState);
    }

    static <T extends @Nullable Object> T fromMaster(BlockGetter level, BlockPos pos, BlockState blockState, Function3<BlockPos, BlockState, FurnitureBlockEntity, @NonNull T> masterGetter, Supplier<T> defaultValue) {
        if(!isValid(level, pos, blockState)) {
            return defaultValue.get();
        }

        var blockEntity = FurnitureBlockHelper.getBlockEntity(level, pos);

        if(blockEntity == null) {
            return defaultValue.get();
        }

        var masterPos = blockEntity.getMasterPos();
        var masterBlockState = masterPos.equals(pos) ? blockState : level.getBlockState(masterPos);

        return masterGetter.apply(masterPos, masterBlockState, blockEntity);
    }

    static @Nullable Identifier resolveModelId(BlockGetter level, BlockPos pos, BlockState blockState) {
        var targetBlockState = blockState;

        if(blockState.is(FurnitureRegistry.PART_BLOCK)) {
            var blockEntity = FurnitureBlockHelper.getBlockEntity(level, pos);

            if(blockEntity == null) {
                return null;
            }

            targetBlockState = level.getBlockState(blockEntity.getMasterPos());
        }

        if(targetBlockState.getBlock() instanceof FurnitureBase furniture) {
            return furniture.getFurnitureModelId(targetBlockState);
        }

        return Optionull.map(targetBlockState.getData(FurnitureRegistry.DATA_MAP), FurnitureDefinition::model);
    }

    static void notifyAllCells(Level level, BlockPos masterPos, BlockState masterBlockState) {
        var modelId = resolveModelId(level, masterPos, masterBlockState);

        if(modelId == null) {
            return;
        }

        var facing = FurnitureBlockHelper.getFacing(level, masterPos);

        for(var cell : FurnitureModelData.getCells(modelId)) {
            var cellPos = masterPos.offset(FurnitureBlockHelper.rotateOffset(cell, facing));
            var blockEntity = FurnitureBlockHelper.getBlockEntity(level, cellPos);

            if(blockEntity != null) {
                blockEntity.notifyClients();
            }
        }
    }
}
