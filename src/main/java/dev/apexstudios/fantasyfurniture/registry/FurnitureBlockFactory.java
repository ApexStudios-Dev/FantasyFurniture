package dev.apexstudios.fantasyfurniture.registry;

import dev.apexstudios.apexcore.api.multiblock.IMultiBlock;
import dev.apexstudios.apexcore.api.multiblock.MultiBlockInfo;
import dev.apexstudios.fantasyfurniture.block.IFurnitureBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

@FunctionalInterface
public interface FurnitureBlockFactory<TBlock extends Block & IFurnitureBlock> {
    TBlock create(
            FurnitureRegistrationContext context,
            FurnitureBlockCollection furnitureBlocks,
            FurnitureKey<TBlock> furnitureKey,
            BlockBehaviour.Properties properties
    );

    static <TBlock extends Block & IFurnitureBlock> FurnitureBlockFactory<TBlock> withoutContext(WithoutContext<TBlock> factory) {
        return (_, furnitureBlocks, furnitureKey, properties) -> factory
                .create(furnitureBlocks, furnitureKey, properties);
    }

    @FunctionalInterface
    interface WithoutContext<TBlock extends Block & IFurnitureBlock> {
        TBlock create(
                FurnitureBlockCollection furnitureBlocks,
                FurnitureKey<TBlock> furnitureKey,
                BlockBehaviour.Properties properties
        );
    }

    @FunctionalInterface
    interface MultiBlock<TBlock extends Block & IFurnitureBlock & IMultiBlock> {
        TBlock create(
                FurnitureRegistrationContext context,
                FurnitureBlockCollection furnitureBlocks,
                FurnitureKey<TBlock> furnitureKey,
                MultiBlockInfo multiBlockInfo,
                BlockBehaviour.Properties properties
        );

        @FunctionalInterface
        interface WithoutContext<TBlock extends Block & IFurnitureBlock & IMultiBlock> {
            TBlock create(
                    FurnitureBlockCollection furnitureBlocks,
                    FurnitureKey<TBlock> furnitureKey,
                    MultiBlockInfo multiBlockInfo,
                    BlockBehaviour.Properties properties
            );
        }
    }
}
