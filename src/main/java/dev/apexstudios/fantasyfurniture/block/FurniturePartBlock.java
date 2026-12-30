package dev.apexstudios.fantasyfurniture.block;

import dev.apexstudios.fantasyfurniture.data.FurnitureDataMaps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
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
            var masterBlockState = masterPos.equals(pos) ? blockState : level.getBlockState(masterPos);
            return super.getCloneItemStack(level, masterPos, masterBlockState, includeData, player);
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

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if(isValid(level, pos)) {
            return;
        }

        level.addParticle(
                new BlockParticleOption(ParticleTypes.BLOCK_MARKER, Blocks.BARRIER.defaultBlockState()),
                pos.getX() + .5D,
                pos.getY() + .5D,
                pos.getZ() + .5D,
                0D, 0D, 0D
        );
    }

    private static boolean isValid(BlockGetter level, BlockPos pos) {
        var blockEntity = FurnitureBlockHelper.getBlockEntity(level, pos);

        if(blockEntity == null) {
            return false;
        }

        var masterPos = blockEntity.getMasterPos();

        if(masterPos.equals(pos)) {
            return false;
        }

        var masterBlockState = level.getBlockState(masterPos);

        if(!(masterBlockState.getBlock() instanceof BaseFurnitureBlock)) {
            return false;
        }

        return FurnitureDataMaps.get(masterBlockState) != null;
    }
}
