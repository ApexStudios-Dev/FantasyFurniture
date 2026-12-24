package dev.apexstudios.fantasyfurniture.block;

import dev.apexstudios.fantasyfurniture.registry.FurnitureBlockCollection;
import dev.apexstudios.fantasyfurniture.registry.FurnitureKey;
import dev.apexstudios.fantasyfurniture.registry.dye.DyeableFurniture;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

public interface IFurnitureBlock {
    FurnitureBlockCollection furnitureBlocks();

    FurnitureKey<?> furnitureKey();

    @ApiStatus.NonExtendable
    default @Nullable DyeableFurniture<?> dyeable() {
        return furnitureBlocks().getDyeable(furnitureKey()).orElse(null);
    }

    @ApiStatus.NonExtendable
    default BlockState defaultFurnitureBlockState(BlockState defaultBlockState) {
        var dyeable = dyeable();

        if(dyeable != null) {
            return dyeable.withDefaultProperty(defaultBlockState);
        }

        return defaultBlockState;
    }

    @ApiStatus.NonExtendable
    default void registerFurnitureProperties(StateDefinition.Builder<Block, BlockState> builder) {
        var dyeable = dyeable();

        if(dyeable != null) {
            dyeable.registerBlockProperty(builder);
        }
    }

    @ApiStatus.NonExtendable
    default boolean shouldChangedFurnitureKeepEntity(BlockState oldBlockState) {
        var dyeable = dyeable();
        return dyeable != null && dyeable.shouldKeepBlockEntity(oldBlockState);
    }

    @ApiStatus.NonExtendable
    default InteractionResult useItemOnFurniture(
            ItemStack itemStack,
            BlockState blockState,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hitResult
    ) {
        return firstPass(
                this::tryDye
        ).invoke(itemStack, blockState, level, pos, player, hand, hitResult);
    }

    @ApiStatus.NonExtendable
    default InteractionResult useWithoutItemFurniture(
            BlockState blockState,
            Level level,
            BlockPos pos,
            Player player,
            BlockHitResult hitResult
    ) {
        return firstPass(
                this::tryUndye
        ).invoke(blockState, level, pos, player, hitResult);
    }

    private InteractionResult tryDye(
            ItemStack itemStack,
            BlockState blockState,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hitResult
    ) {
        if(player.isSecondaryUseActive()) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }

        var dyeable = dyeable();

        if(dyeable == null){
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }

        var dyeColor = DyeColor.getColor(itemStack);

        if(dyeColor == null) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }

        var nextBlockState = dyeable.dyedBlockState(blockState, itemStack);
        return trySetBlock(level, pos, blockState, nextBlockState, player);
    }

    private InteractionResult tryUndye(
            BlockState blockState,
            Level level,
            BlockPos pos,
            Player player,
            BlockHitResult hitResult
    ) {
        if(!player.isSecondaryUseActive()) {
            return InteractionResult.PASS;
        }

        var dyeable = dyeable();

        if(dyeable == null) {
            return InteractionResult.PASS;
        }

        var nextBlockState = dyeable.undyedBlockState(blockState);
        return trySetBlock(level, pos, blockState, nextBlockState, player);
    }

    static InteractionResult trySetBlock(
            Level level,
            BlockPos pos,
            BlockState oldBlockState,
            BlockState newBlockState,
            Player player
    ) {
        if(newBlockState == oldBlockState) {
            return InteractionResult.PASS;
        }

        if(!level.isClientSide()) {
            level.setBlockAndUpdate(pos, newBlockState);
            level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS);
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        }

        return InteractionResult.SUCCESS;
    }

    static InteractionResult trySetBlock(
            Level level,
            BlockPos pos,
            BlockState oldBlockState,
            BlockState newBlockState,
            Player player,
            ItemStack itemStack
    ) {
        var result = trySetBlock(level, pos, oldBlockState, newBlockState, player);

        if(result.consumesAction() && !level.isClientSide()) {
            itemStack.consume(1, player);
        }

        return result;
    }

    static UseItemOn firstPass(UseItemOn... actions) {
        return (itemStack, blockState, level, pos, player, hand, hitResult) -> {
            for(var action : actions) {
                var result = action.invoke(itemStack, blockState, level, pos, player, hand, hitResult);

                if(result.consumesAction()) {
                    return result;
                }

                if(result == InteractionResult.FAIL) {
                    return InteractionResult.FAIL;
                }
            }

            return InteractionResult.TRY_WITH_EMPTY_HAND;
        };
    }

    static UseWithoutItem firstPass(UseWithoutItem... actions) {
        return (blockState, level, pos, player, hitResult) -> {
            for(var action : actions) {
                var result = action.invoke(blockState, level, pos, player, hitResult);

                if(result.consumesAction()) {
                    return result;
                }

                if(result == InteractionResult.FAIL) {
                    return InteractionResult.FAIL;
                }
            }

            return InteractionResult.PASS;
        };
    }

    @FunctionalInterface
    interface UseItemOn {
        InteractionResult invoke(
                ItemStack itemStack,
                BlockState blockState,
                Level level,
                BlockPos pos,
                Player player,
                InteractionHand hand,
                BlockHitResult hitResult
        );
    }

    @FunctionalInterface
    interface UseWithoutItem {
        InteractionResult invoke(
                BlockState blockState,
                Level level,
                BlockPos pos,
                Player player,
                BlockHitResult hitResult
        );
    }
}
