package dev.apexstudios.fantasyfurniture.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.common.util.BlockRelocability;
import org.jspecify.annotations.Nullable;

public class FurniturePartBlock extends BaseFurnitureBlock {
    public FurniturePartBlock(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState blockState, boolean includeData, Player player) {
        if(level.getBlockEntity(pos) instanceof FurnitureBlockEntity blockEntity) {
            var masterPos = blockEntity.getMasterPos();
            var masterBlockState = level.getBlockState(masterPos);
            return masterBlockState.getCloneItemStack(masterPos, level, includeData, player);
        }

        return ItemStack.EMPTY;
    }

    @Override
    public PushReaction getPistonPushReaction(BlockState blockState) {
        return PushReaction.IMMOVEABLE;
    }

    @Override
    public BlockRelocability getRelocability(LevelReader level, BlockPos pos, BlockState blockState) {
        return BlockRelocability.No.INSTANCE;
    }

    @Override
    public void spawnDestroyByEntityParticles(Level level, @Nullable Entity entity, BlockPos pos, BlockState blockState) {
        // particles only at master pos
    }
}
