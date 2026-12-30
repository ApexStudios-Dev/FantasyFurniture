package dev.apexstudios.fantasyfurniture.block;

import dev.apexstudios.fantasyfurniture.FurnitureRegistry;
import dev.apexstudios.fantasyfurniture.data.FurnitureDataMaps;
import dev.apexstudios.fantasyfurniture.data.FurnitureDefinition;
import dev.apexstudios.fantasyfurniture.data.PlacementRotation;
import net.minecraft.Optionull;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import org.jspecify.annotations.Nullable;

public class FurnitureBlock extends BaseFurnitureBlock {
    public FurnitureBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        var blockState = super.getStateForPlacement(context);

        if(blockState == null) {
            return null;
        }

        var facing = FurnitureBlockHelper.getPlacementFacing(this, context);

        if(!FurnitureBlockHelper.canPlaceAll(this, context, facing)) {
            return null;
        }

        return blockState;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState blockState, @Nullable LivingEntity by, ItemStack itemStack) {
        super.setPlacedBy(level, pos, blockState, by, itemStack);

        if(level.isClientSide()) {
            return;
        }

        var furniture = FurnitureDataMaps.get(this);
        var facing = Optionull.mapOrDefault(furniture, FurnitureDefinition::placementRotation, PlacementRotation.NONE)
                .resolveFacing(by);

        if(level.getBlockEntity(pos) instanceof FurnitureBlockEntity blockEntity) {
            blockEntity.setup(pos, BlockPos.ZERO, facing);
        }

        if(furniture == null) {
            return;
        }

        var partBlockState = FurnitureRegistry.PART_BLOCK.value().defaultBlockState();

        for(var cell : FurnitureDataMaps.getCells(this)) {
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

    @Override
    public void animateTick(BlockState blockState, Level level, BlockPos pos, RandomSource random) {
        var furniture = FurnitureDataMaps.get(blockState);

        if(furniture == null || furniture.particles().isEmpty()) {
            return;
        }

        if(blockState.hasProperty(BlockStateProperties.LIT) && blockState.getValue(BlockStateProperties.LIT)) {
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
}
