package dev.apexstudios.fantasyfurniture.royal.data;

import dev.apexstudios.fantasyfurniture.registry.FurnitureKeys;
import dev.apexstudios.fantasyfurniture.registry.datagen.FurnitureSetDatagenConfig;
import dev.apexstudios.fantasyfurniture.registry.datagen.loot.FurnitureLootHandlers;
import dev.apexstudios.fantasyfurniture.registry.datagen.model.FurnitureModelHandlers;
import dev.apexstudios.fantasyfurniture.registry.datagen.model.FurnitureModels;
import dev.apexstudios.fantasyfurniture.registry.datagen.tag.FurnitureTagHandlers;
import dev.apexstudios.fantasyfurniture.royal.RoyalFurnitureSet;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

@Mod(value = RoyalFurnitureSet.ID, dist = Dist.CLIENT)
public final class RoyalFurnitureSetDataEntryPoint {
    public RoyalFurnitureSetDataEntryPoint() {
        FurnitureModelHandlers.registerDefault();
        FurnitureLootHandlers.registerDefault();
        FurnitureTagHandlers.registerDefault();
        // FurnitureDataMapHandlers.registerDefault();

        FurnitureTagHandlers.registerBlockItemTags(FurnitureKeys.STAIRS, BlockItemTags.STAIRS);
        FurnitureTagHandlers.registerBlockItemTags(FurnitureKeys.SLAB, BlockItemTags.SLABS);
        FurnitureTagHandlers.registerBlockItemTags(FurnitureKeys.FENCE, BlockItemTags.FENCES);
        FurnitureTagHandlers.registerBlockItemTags(FurnitureKeys.TRAPDOOR, BlockItemTags.TRAPDOORS);
        FurnitureTagHandlers.BLOCK.registerTags(FurnitureKeys.PRESSURE_PLATE, BlockTags.PRESSURE_PLATES);

        FurnitureModelHandlers.register(FurnitureKeys.STAIRS, FurnitureModels.stairs(FurnitureKeys.BRICKS));
        FurnitureModelHandlers.register(FurnitureKeys.SLAB, FurnitureModels.slab(FurnitureKeys.BRICKS));
        FurnitureModelHandlers.register(FurnitureKeys.FENCE, FurnitureModels.fence(FurnitureKeys.BRICKS));
        FurnitureModelHandlers.register(FurnitureKeys.FENCE_GATE, FurnitureModels.fenceGate(FurnitureKeys.BRICKS));
        FurnitureModelHandlers.register(FurnitureKeys.PRESSURE_PLATE, FurnitureModels.pressurePlate(FurnitureKeys.BRICKS));
        FurnitureModelHandlers.register(FurnitureKeys.SIGN, FurnitureModels.sign(FurnitureKeys.BRICKS));
        FurnitureModelHandlers.register(FurnitureKeys.HANGING_SIGN, FurnitureModels.hangingSign(FurnitureKeys.BRICKS));

        FurnitureSetDatagenConfig.builder(RoyalFurnitureSet.FURNITURE_SET).build(RoyalFurnitureSet.REGISTREE);
    }
}
