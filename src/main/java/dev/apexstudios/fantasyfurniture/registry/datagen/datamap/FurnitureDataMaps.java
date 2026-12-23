package dev.apexstudios.fantasyfurniture.registry.datagen.datamap;

import dev.apexstudios.fantasyfurniture.block.IFurnitureBlock;
import dev.apexstudios.fantasyfurniture.registry.FurnitureKeys;
import dev.apexstudios.fantasyfurniture.registry.datagen.FurnitureDatagenHandler;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FireBlock;
import net.neoforged.neoforge.registries.datamaps.builtin.Flammable;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

public interface FurnitureDataMaps {
    static <TBlock extends Block & IFurnitureBlock> FurnitureDatagenHandler.Action<FurnitureDataMapProviderContext, TBlock> flammable(int igniteOdds, int burnOdds) {
        return (provider, entry) -> provider
                .builder(NeoForgeDataMaps.FLAMMABLE)
                .add(entry.entry().blockId(), new Flammable(igniteOdds, burnOdds), false);
    }

    static FurnitureDatagenHandler.Builder<FurnitureDataMapProviderContext, ?> registerDefaults(FurnitureDatagenHandler.Builder<FurnitureDataMapProviderContext, ?> dataMaps) {
        return dataMaps.addAction(FurnitureKeys.CHAIR, flammable(FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM))
                .addAction(FurnitureKeys.STOOL, flammable(FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM))
                .addAction(FurnitureKeys.BENCH, flammable(FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM))
                .addAction(FurnitureKeys.SOFA, flammable(FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM))
                .addAction(FurnitureKeys.CUSHION, flammable(FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM))
                .addAction(FurnitureKeys.BED_SINGLE, flammable(FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM))
                .addAction(FurnitureKeys.BED_DOUBLE, flammable(FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM))
                .addAction(FurnitureKeys.TABLE, flammable(FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM))
                .addAction(FurnitureKeys.DESK, flammable(FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM))
                .addAction(FurnitureKeys.COUNTER, flammable(FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM))
                .addAction(FurnitureKeys.SHELF, flammable(FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM))
                .addAction(FurnitureKeys.CHEST, flammable(FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM))
                .addAction(FurnitureKeys.DRAWER, flammable(FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM))
                .addAction(FurnitureKeys.DRESSER, flammable(FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM))
                .addAction(FurnitureKeys.BOOKSHELF, flammable(FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM))
                .addAction(FurnitureKeys.WARDROBE, flammable(FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM))
                .addAction(FurnitureKeys.LOCKBOX, flammable(FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM))
                .addAction(FurnitureKeys.PLANKS, flammable(FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM))
                .addAction(FurnitureKeys.STAIRS, flammable(FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM))
                .addAction(FurnitureKeys.SLAB, flammable(FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM))
                .addAction(FurnitureKeys.FENCE, flammable(FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM))
                .addAction(FurnitureKeys.FENCE_GATE, flammable(FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM))
                .addAction(FurnitureKeys.WOOL, flammable(FireBlock.IGNITE_EASY, FireBlock.BURN_EASY))
                .addAction(FurnitureKeys.CARPET, flammable(FireBlock.IGNITE_INSTANT, FireBlock.BURN_MEDIUM));
    }
}
