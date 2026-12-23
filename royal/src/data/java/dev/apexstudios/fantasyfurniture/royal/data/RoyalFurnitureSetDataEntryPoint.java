package dev.apexstudios.fantasyfurniture.royal.data;

import dev.apexstudios.fantasyfurniture.registry.FurnitureKeys;
import dev.apexstudios.fantasyfurniture.registry.datagen.FurnitureSetDatagenConfig;
import dev.apexstudios.fantasyfurniture.registry.datagen.datamap.FurnitureDataMaps;
import dev.apexstudios.fantasyfurniture.registry.datagen.model.FurnitureModels;
import dev.apexstudios.fantasyfurniture.royal.RoyalFurnitureSet;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.FireBlock;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

@Mod(value = RoyalFurnitureSet.ID, dist = Dist.CLIENT)
public final class RoyalFurnitureSetDataEntryPoint {
    public RoyalFurnitureSetDataEntryPoint() {
        FurnitureSetDatagenConfig.builder(RoyalFurnitureSet.FURNITURE_SET)
                .models(models -> models
                        .replaceActions(FurnitureKeys.STAIRS, FurnitureModels.stairs(FurnitureKeys.BRICKS))
                        .replaceActions(FurnitureKeys.SLAB, FurnitureModels.slab(FurnitureKeys.BRICKS))
                        .replaceActions(FurnitureKeys.FENCE, FurnitureModels.fence(FurnitureKeys.BRICKS))
                        .replaceActions(FurnitureKeys.FENCE_GATE, FurnitureModels.fenceGate(FurnitureKeys.BRICKS))
                        .replaceActions(FurnitureKeys.PRESSURE_PLATE, FurnitureModels.pressurePlate(FurnitureKeys.BRICKS))
                        .replaceActions(FurnitureKeys.SIGN, FurnitureModels.sign(FurnitureKeys.BRICKS))
                        .replaceActions(FurnitureKeys.HANGING_SIGN, FurnitureModels.hangingSign(FurnitureKeys.BRICKS))
                )
                .blockItemTags(tags -> tags
                        .clear(FurnitureKeys.PRESSURE_PLATE)

                        .replace(FurnitureKeys.STAIRS, BlockItemTags.STAIRS)
                        .replace(FurnitureKeys.SLAB, BlockItemTags.SLABS)
                        .replace(FurnitureKeys.FENCE, BlockItemTags.FENCES)
                        .replace(FurnitureKeys.TRAPDOOR, BlockItemTags.TRAPDOORS)
                )
                .blockTags(tags -> tags
                        .add(FurnitureKeys.PRESSURE_PLATE, BlockTags.PRESSURE_PLATES)
                )
                .dataMaps(dataMaps -> dataMaps
                        .clearActions()
                        .addAction(FurnitureKeys.WOOL, FurnitureDataMaps.flammable(FireBlock.IGNITE_EASY, FireBlock.BURN_EASY))
                        .addAction(FurnitureKeys.CARPET, FurnitureDataMaps.flammable(FireBlock.IGNITE_INSTANT, FireBlock.BURN_MEDIUM))
                )
                .build(RoyalFurnitureSet.REGISTREE);
    }
}
