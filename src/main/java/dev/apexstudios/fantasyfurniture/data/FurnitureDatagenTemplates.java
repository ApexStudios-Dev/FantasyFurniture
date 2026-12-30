package dev.apexstudios.fantasyfurniture.data;

import dev.apexstudios.fantasyfurniture.set.FurnitureKey;
import dev.apexstudios.fantasyfurniture.set.FurnitureKeys;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.FireBlock;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.registries.datamaps.builtin.Flammable;

public interface FurnitureDatagenTemplates {
    FurnitureDatagenTemplate WOOL = FurnitureDatagenTemplate.builder()
            .addBlockItemTag(FurnitureKeys.WOOL, BlockItemTags.WOOL)
            .addBlockItemTag(FurnitureKeys.CARPET, BlockItemTags.WOOL_CARPETS)
            .overrideModel(FurnitureKeys.WOOL, FurnitureDatagenActions.cubeAll())
            .overrideModel(FurnitureKeys.CARPET, FurnitureDatagenActions.carpet(FurnitureKeys.WOOL))
            .overrideFlammable(FurnitureKeys.WOOL, new Flammable(FireBlock.BURN_EASY, FireBlock.IGNITE_EASY))
            .overrideFlammable(FurnitureKeys.CARPET, new Flammable(FireBlock.BURN_MEDIUM, FireBlock.IGNITE_INSTANT))
            .build();

    static FurnitureDatagenTemplate buildingBlocks(FurnitureKey<?> baseKey) {
        return FurnitureDatagenTemplate.builder()
                .overrideModel(baseKey, FurnitureDatagenActions.cubeAll())
                .overrideModel(FurnitureKeys.STAIRS, FurnitureDatagenActions.stairs(baseKey))
                .overrideModel(FurnitureKeys.SLAB, FurnitureDatagenActions.slab(baseKey))
                .overrideModel(FurnitureKeys.FENCE, FurnitureDatagenActions.fence(baseKey))
                .overrideModel(FurnitureKeys.FENCE_GATE, FurnitureDatagenActions.fenceGate(baseKey))
                .overrideModel(FurnitureKeys.PRESSURE_PLATE, FurnitureDatagenActions.pressurePlate(baseKey))
                .overrideModel(FurnitureKeys.TRAPDOOR, FurnitureDatagenActions.trapdoor())
                .overrideModel(FurnitureKeys.SIGN, FurnitureDatagenActions.sign(baseKey))
                .overrideModel(FurnitureKeys.HANGING_SIGN, FurnitureDatagenActions.hangingSign(baseKey))
                .overrideLoot(FurnitureKeys.SLAB, FurnitureDatagenActions.slabLoot())
                .addBlockItemTag(FurnitureKeys.SIGN, BlockItemTags.SIGNS)
                .addBlockItemTag(FurnitureKeys.HANGING_SIGN, BlockItemTags.HANGING_SIGNS)
                .build();
    }

    FurnitureDatagenTemplate WOODEN = FurnitureDatagenTemplate.builder()
            .defaultModel(FurnitureDatagenActions.furnitureSimple())
            .defaultLoot(FurnitureDatagenActions.dropSelf())
            .defaultFlammable(new Flammable(FireBlock.BURN_HARD, FireBlock.IGNITE_HARD))
            .addLightCell(FurnitureKeys.FLOOR_LIGHT, new BlockPos(0, 1, 0))
            .overrideModel(FurnitureKeys.CHANDELIER, FurnitureDatagenActions.furnitureSimple())
            .overridePlacementRotation(FurnitureKeys.CHANDELIER, PlacementRotation.NONE)
            .overridePlacementRotation(FurnitureKeys.FLOOR_LIGHT, PlacementRotation.NONE)
            .withTemplate(buildingBlocks(FurnitureKeys.PLANKS))
            .addBlockItemTag(FurnitureKeys.PLANKS, BlockItemTags.PLANKS)
            .addBlockItemTag(FurnitureKeys.STAIRS, BlockItemTags.WOODEN_STAIRS)
            .addBlockItemTag(FurnitureKeys.SLAB, BlockItemTags.WOODEN_SLABS)
            .addBlockItemTag(FurnitureKeys.FENCE, BlockItemTags.WOODEN_FENCES)
            .addBlockItemTag(FurnitureKeys.FENCE_GATE, Tags.BlockItems.FENCE_GATES_WOODEN)
            .addBlockItemTag(FurnitureKeys.TRAPDOOR, BlockItemTags.WOODEN_TRAPDOORS)
            .addBlockItemTag(FurnitureKeys.PRESSURE_PLATE, BlockItemTags.WOODEN_PRESSURE_PLATES)
            .withTemplate(WOOL)
            .build();

    FurnitureDatagenTemplate STONE = WOODEN.derive()
            .defaultFlammable(null)
            .withTemplate(buildingBlocks(FurnitureKeys.BRICKS))
            .clearBlockItemTags(FurnitureKeys.PLANKS)
            .replaceBlockItemTag(FurnitureKeys.STAIRS, BlockItemTags.STAIRS)
            .replaceBlockItemTag(FurnitureKeys.SLAB, BlockItemTags.SLABS)
            .replaceBlockItemTag(FurnitureKeys.FENCE, BlockItemTags.FENCES)
            .replaceBlockItemTag(FurnitureKeys.FENCE_GATE, BlockItemTags.FENCE_GATES)
            .replaceBlockItemTag(FurnitureKeys.TRAPDOOR, BlockItemTags.TRAPDOORS)
            .clearBlockItemTags(FurnitureKeys.PRESSURE_PLATE)
            .addBlockTag(FurnitureKeys.PRESSURE_PLATE, BlockTags.PRESSURE_PLATES)
            .build();

    FurnitureDatagenTemplate BONE = STONE.derive().build();
}
