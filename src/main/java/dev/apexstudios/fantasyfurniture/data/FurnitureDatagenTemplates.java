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
                .overridePlacementRotation(FurnitureKeys.CHANDELIER, PlacementRotation.NONE)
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
                .overrideFlammable(FurnitureKeys.DOOR_SINGLE, null)
                .overrideFlammable(FurnitureKeys.DOOR_DOUBLE, null)
                .overrideFlammable(FurnitureKeys.TRAPDOOR, null)
                .overrideFlammable(FurnitureKeys.PRESSURE_PLATE, null)
                .overrideFlammable(FurnitureKeys.SIGN, null)
                .overrideFlammable(FurnitureKeys.HANGING_SIGN, null)
                .addBlockItemTag(FurnitureKeys.DOOR_SINGLE, BlockItemTags.DOORS)
                .addBlockItemTag(FurnitureKeys.DOOR_DOUBLE, BlockItemTags.DOORS)
                .addBlockItemTag(FurnitureKeys.FENCE, Tags.BlockItems.FENCES)
                .addBlockItemTag(FurnitureKeys.FENCE_GATE, Tags.BlockItems.FENCE_GATES)
                .addBlockItemTag(FurnitureKeys.TRAPDOOR, BlockItemTags.TRAPDOORS)
                .addBlockItemTag(FurnitureKeys.SIGN, BlockItemTags.SIGNS)
                .addBlockItemTag(FurnitureKeys.HANGING_SIGN, BlockItemTags.HANGING_SIGNS)
                .build();
    }

    FurnitureDatagenTemplate WOODEN = FurnitureDatagenTemplate.builder()
            .defaultModel(FurnitureDatagenActions.furnitureSimple())
            .defaultLoot(FurnitureDatagenActions.dropSelf())
            .defaultFlammable(new Flammable(FireBlock.BURN_MEDIUM, FireBlock.IGNITE_HARD))
            .addGlobalBlockTag(BlockTags.MINEABLE_WITH_AXE)
            .withTemplate(buildingBlocks(FurnitureKeys.PLANKS))
            .withTemplate(WOOL)
            .addLightCell(FurnitureKeys.FLOOR_LIGHT, new BlockPos(0, 1, 0))
            .addBlockItemTag(FurnitureKeys.BOOKSHELF, Tags.BlockItems.BOOKSHELVES)
            .addBlockItemTag(FurnitureKeys.CHEST, Tags.BlockItems.CHESTS, Tags.BlockItems.CHESTS_WOODEN)
            .addBlockItemTag(FurnitureKeys.DRAWER, Tags.BlockItems.CHESTS, Tags.BlockItems.CHESTS_WOODEN)
            .addBlockItemTag(FurnitureKeys.DRESSER, Tags.BlockItems.CHESTS, Tags.BlockItems.CHESTS_WOODEN)
            .addBlockItemTag(FurnitureKeys.WARDROBE, Tags.BlockItems.CHESTS, Tags.BlockItems.CHESTS_WOODEN)
            .addBlockItemTag(FurnitureKeys.LOCKBOX, Tags.BlockItems.CHESTS, Tags.BlockItems.CHESTS_WOODEN)
            .addBlockItemTag(FurnitureKeys.OVEN, Tags.BlockItems.PLAYER_WORKSTATIONS_FURNACES)
            .addBlockTag(FurnitureKeys.BOOKSHELF, BlockTags.ENCHANTMENT_POWER_PROVIDER)
            .addBlockTag(FurnitureKeys.CUSHION, BlockTags.CATS_CAN_SIT_ON)
            .addBlockTag(FurnitureKeys.CHAIR, BlockTags.CATS_CAN_SIT_ON)
            .addBlockTag(FurnitureKeys.STOOL, BlockTags.CATS_CAN_SIT_ON)
            .addBlockTag(FurnitureKeys.BENCH, BlockTags.CATS_CAN_SIT_ON)
            .addBlockTag(FurnitureKeys.SOFA, BlockTags.CATS_CAN_SIT_ON)
            .addBlockTag(FurnitureKeys.WALL_LIGHT, BlockTags.WALL_POST_OVERRIDE)
            .addBlockTag(FurnitureKeys.FLOOR_LIGHT, BlockTags.WALL_POST_OVERRIDE)
            .addBlockTag(FurnitureKeys.CHANDELIER, BlockTags.WALL_POST_OVERRIDE)
            .addBlockItemTag(FurnitureKeys.PLANKS, BlockItemTags.PLANKS)
            .addBlockItemTag(FurnitureKeys.DOOR_SINGLE, BlockItemTags.WOODEN_DOORS)
            .addBlockItemTag(FurnitureKeys.DOOR_DOUBLE, BlockItemTags.WOODEN_DOORS)
            .addBlockTag(FurnitureKeys.DOOR_SINGLE, BlockTags.MOB_INTERACTABLE_DOORS)
            .addBlockTag(FurnitureKeys.DOOR_DOUBLE, BlockTags.MOB_INTERACTABLE_DOORS)
            .addBlockItemTag(FurnitureKeys.BED_SINGLE, BlockItemTags.BEDS)
            .addBlockItemTag(FurnitureKeys.BED_DOUBLE, BlockItemTags.BEDS)
            .addBlockTag(FurnitureKeys.BED_SINGLE, BlockTags.CATS_CAN_LIE_ON, BlockTags.VILLAGERS_CAN_SLEEP_ON_BED, BlockTags.VILLAGER_BABIES_CAN_JUMP_ON_BED)
            .addBlockTag(FurnitureKeys.BED_DOUBLE, BlockTags.CATS_CAN_LIE_ON, BlockTags.VILLAGERS_CAN_SLEEP_ON_BED, BlockTags.VILLAGER_BABIES_CAN_JUMP_ON_BED)
            .overrideFlammable(FurnitureKeys.BED_SINGLE, new Flammable(FireBlock.BURN_EASY, FireBlock.IGNITE_EASY))
            .overrideFlammable(FurnitureKeys.BED_DOUBLE, new Flammable(FireBlock.BURN_EASY, FireBlock.IGNITE_EASY))
            .addBlockItemTag(FurnitureKeys.STAIRS, BlockItemTags.WOODEN_STAIRS)
            .addBlockItemTag(FurnitureKeys.SLAB, BlockItemTags.WOODEN_SLABS)
            .addBlockItemTag(FurnitureKeys.FENCE, BlockItemTags.WOODEN_FENCES, Tags.BlockItems.FENCES_WOODEN)
            .addBlockItemTag(FurnitureKeys.FENCE_GATE, Tags.BlockItems.FENCE_GATES_WOODEN)
            .addBlockItemTag(FurnitureKeys.TRAPDOOR, BlockItemTags.WOODEN_TRAPDOORS)
            .addBlockItemTag(FurnitureKeys.PRESSURE_PLATE, BlockItemTags.WOODEN_PRESSURE_PLATES)
            .build();

    FurnitureDatagenTemplate STONE = WOODEN.derive()
            .defaultFlammable(null)
            .clearGlobalBlockTags()
            .addGlobalBlockTag(BlockTags.MINEABLE_WITH_PICKAXE)
            .withTemplate(buildingBlocks(FurnitureKeys.BRICKS))
            .clearBlockItemTags(FurnitureKeys.PLANKS)
            .replaceBlockItemTag(FurnitureKeys.DOOR_SINGLE, BlockItemTags.DOORS)
            .replaceBlockItemTag(FurnitureKeys.DOOR_DOUBLE, BlockItemTags.DOORS)
            .clearBlockTags(FurnitureKeys.DOOR_SINGLE)
            .clearBlockTags(FurnitureKeys.DOOR_DOUBLE)
            .replaceBlockItemTag(FurnitureKeys.CHEST, Tags.BlockItems.CHESTS)
            .replaceBlockItemTag(FurnitureKeys.DRAWER, Tags.BlockItems.CHESTS)
            .replaceBlockItemTag(FurnitureKeys.DRESSER, Tags.BlockItems.CHESTS)
            .replaceBlockItemTag(FurnitureKeys.WARDROBE, Tags.BlockItems.CHESTS)
            .replaceBlockItemTag(FurnitureKeys.LOCKBOX, Tags.BlockItems.CHESTS)
            .replaceBlockItemTag(FurnitureKeys.STAIRS, BlockItemTags.STAIRS)
            .replaceBlockItemTag(FurnitureKeys.SLAB, BlockItemTags.SLABS)
            .replaceBlockItemTag(FurnitureKeys.FENCE, BlockItemTags.FENCES, Tags.BlockItems.FENCES)
            .replaceBlockItemTag(FurnitureKeys.FENCE_GATE, BlockItemTags.FENCE_GATES, Tags.BlockItems.FENCE_GATES)
            .replaceBlockItemTag(FurnitureKeys.TRAPDOOR, BlockItemTags.TRAPDOORS)
            .clearBlockItemTags(FurnitureKeys.PRESSURE_PLATE)
            .addBlockTag(FurnitureKeys.PRESSURE_PLATE, BlockTags.PRESSURE_PLATES)
            .build();

    FurnitureDatagenTemplate BONE = STONE.derive().build();
}
