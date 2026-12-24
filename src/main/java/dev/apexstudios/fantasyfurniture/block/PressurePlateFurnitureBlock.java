package dev.apexstudios.fantasyfurniture.block;

import dev.apexstudios.fantasyfurniture.registry.FurnitureBlockCollection;
import dev.apexstudios.fantasyfurniture.registry.FurnitureKey;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.phys.BlockHitResult;

public class PressurePlateFurnitureBlock extends PressurePlateBlock implements IFurnitureBlock {
    private final FurnitureBlockCollection furnitureBlocks;
    private final FurnitureKey<?> furnitureKey;

    public PressurePlateFurnitureBlock(
            FurnitureBlockCollection furnitureBlocks,
            FurnitureKey<?> furnitureKey,
            BlockSetType blockSetType,
            Properties properties
    ) {
        this.furnitureBlocks = furnitureBlocks;
        this.furnitureKey = furnitureKey;

        super(blockSetType, properties);

        registerDefaultState(defaultFurnitureBlockState(defaultBlockState()));
    }

    @Override
    public final FurnitureBlockCollection furnitureBlocks() {
        return furnitureBlocks;
    }

    @Override
    public final FurnitureKey<?> furnitureKey() {
        return furnitureKey;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        registerFurnitureProperties(builder);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack itemStack, BlockState blockState, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        return IFurnitureBlock.firstPass(
                this::useItemOnFurniture,
                super::useItemOn
        ).invoke(itemStack, blockState, level, pos, player, hand, hitResult);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState blockState, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        return IFurnitureBlock.firstPass(
                this::useWithoutItemFurniture,
                super::useWithoutItem
        ).invoke(blockState, level, pos, player, hitResult);
    }

    @Override
    protected boolean shouldChangedStateKeepBlockEntity(BlockState oldBlockState) {
        return shouldChangedFurnitureKeepEntity(oldBlockState) || super.shouldChangedStateKeepBlockEntity(oldBlockState);
    }
}
