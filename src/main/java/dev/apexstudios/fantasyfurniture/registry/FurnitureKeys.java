package dev.apexstudios.fantasyfurniture.registry;

import dev.apexstudios.apexcore.api.multiblock.IMultiBlock;
import dev.apexstudios.fantasyfurniture.block.BaseFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.CarpetFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.CeilingHangingSignFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.FenceFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.FenceGateFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.FurnitureBedMultiBlock;
import dev.apexstudios.fantasyfurniture.block.FurnitureDoorMultiBlock;
import dev.apexstudios.fantasyfurniture.block.FurnitureMultiBlock;
import dev.apexstudios.fantasyfurniture.block.PressurePlateFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.SlabFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.StairFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.StandingSignFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.TrapDoorFurnitureBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public interface FurnitureKeys {
    // Defaults assume wooden
    FurnitureKey<FurnitureMultiBlock> CHAIR = FurnitureKey.of(
            "chair",
            BlockBehaviour.Properties::noOcclusion
    );

    FurnitureKey<BaseFurnitureBlock> STOOL = FurnitureKey.of(
            "stool",
            BlockBehaviour.Properties::noOcclusion
    );

    FurnitureKey<FurnitureMultiBlock> BENCH = FurnitureKey.of(
            "bench",
            BlockBehaviour.Properties::noOcclusion
    );

    FurnitureKey<BaseFurnitureBlock> SOFA = FurnitureKey.of(
            "sofa",
            BlockBehaviour.Properties::noOcclusion
    );

    FurnitureKey<BaseFurnitureBlock> CUSHION = FurnitureKey.of(
            "cushion",
            BlockBehaviour.Properties::noOcclusion
    );

    FurnitureKey<FurnitureBedMultiBlock> BED_SINGLE = FurnitureKey.of(
            "bed_single",
            FurnitureKeys::bedBlock
    );

    FurnitureKey<FurnitureBedMultiBlock> BED_DOUBLE = FurnitureKey.of(
            "bed_double",
            FurnitureKeys::bedBlock
    );

    FurnitureKey<BaseFurnitureBlock> TABLE = FurnitureKey.of(
            "table",
            BlockBehaviour.Properties::noOcclusion
    );

    FurnitureKey<FurnitureMultiBlock> DESK = FurnitureKey.of(
            "desk",
            BlockBehaviour.Properties::noOcclusion
    );

    FurnitureKey<BaseFurnitureBlock> COUNTER = FurnitureKey.of(
            "counter",
            BlockBehaviour.Properties::noOcclusion
    );

    FurnitureKey<BaseFurnitureBlock> SHELF = FurnitureKey.of(
            "shelf",
            BlockBehaviour.Properties::noOcclusion
    );

    FurnitureKey<FurnitureMultiBlock> CHEST = FurnitureKey.of(
            "chest",
            BlockBehaviour.Properties::noOcclusion
    );

    FurnitureKey<BaseFurnitureBlock> DRAWER = FurnitureKey.of(
            "drawer",
            BlockBehaviour.Properties::noOcclusion
    );

    FurnitureKey<FurnitureMultiBlock> DRESSER = FurnitureKey.of(
            "dresser",
            BlockBehaviour.Properties::noOcclusion
    );

    FurnitureKey<FurnitureMultiBlock> BOOKSHELF = FurnitureKey.of(
            "bookshelf",
            BlockBehaviour.Properties::noOcclusion
    );

    FurnitureKey<FurnitureMultiBlock> WARDROBE = FurnitureKey.of(
            "wardrobe",
            BlockBehaviour.Properties::noOcclusion
    );

    FurnitureKey<BaseFurnitureBlock> LOCKBOX = FurnitureKey.of(
            "lockbox",
            BlockBehaviour.Properties::noOcclusion
    );

    FurnitureKey<BaseFurnitureBlock> OVEN = FurnitureKey.of(
            "oven",
            properties -> lit(properties).noOcclusion()
    );

    FurnitureKey<BaseFurnitureBlock> CHANDELIER = FurnitureKey.of(
            "chandelier",
            properties -> properties.lightLevel(_ -> 14).noOcclusion()
    );

    FurnitureKey<FurnitureMultiBlock> FLOOR_LIGHT = FurnitureKey.of(
            "floor_light",
            properties -> properties.lightLevel(blockState -> IMultiBlock.isOrigin(blockState) ? 0 : 14).noOcclusion()
    );

    FurnitureKey<BaseFurnitureBlock> WALL_LIGHT = FurnitureKey.of(
            "wall_light",
            properties -> properties
                    .noOcclusion()
                    .lightLevel(_ -> 14)
                    .noCollision()
                    .instabreak()
                    .pushReaction(PushReaction.POPPED)
    );

    FurnitureKey<FurnitureDoorMultiBlock> DOOR_SINGLE = FurnitureKey.of(
            "door_single",
            BlockBehaviour.Properties::noOcclusion
    );

    FurnitureKey<FurnitureDoorMultiBlock> DOOR_DOUBLE = FurnitureKey.of(
            "door_double",
            BlockBehaviour.Properties::noOcclusion
    );

    FurnitureKey<BaseFurnitureBlock> PAINTING_SMALL = FurnitureKey.of(
            "painting_small",
            BlockBehaviour.Properties::noOcclusion
    );

    FurnitureKey<FurnitureMultiBlock> PAINTING_WIDE = FurnitureKey.of(
            "painting_wide",
            BlockBehaviour.Properties::noOcclusion
    );

    // Stone
    FurnitureKey<BaseFurnitureBlock> BRICKS = FurnitureKey.of("bricks");

    // Oak Planks
    FurnitureKey<BaseFurnitureBlock> PLANKS = FurnitureKey.of("planks");

    // Oak Stairs
    FurnitureKey<StairFurnitureBlock> STAIRS = FurnitureKey.of(
            "stairs",
            properties -> properties.isViewBlocking(Blocks.NEAR_PLANE_INTERSECTS_OUTLINE)
    );

    // Oak Slab
    FurnitureKey<SlabFurnitureBlock> SLAB = FurnitureKey.of(
            "slab",
            properties -> properties.isViewBlocking(Blocks.NEAR_PLANE_INTERSECTS_OUTLINE)
    );

    // Oak Fence
    FurnitureKey<FenceFurnitureBlock> FENCE = FurnitureKey.of(
            "fence",
            BlockBehaviour.Properties::forceSolidOn
    );

    // Oak Fence Gate
    FurnitureKey<FenceGateFurnitureBlock> FENCE_GATE = FurnitureKey.of(
            "fence_gate",
            BlockBehaviour.Properties::forceSolidOn
    );

    // Oak TrapDoor
    FurnitureKey<TrapDoorFurnitureBlock> TRAPDOOR = FurnitureKey.of(
            "trapdoor",
            properties -> properties.noOcclusion().isValidSpawn(Blocks::never)
    );

    // Oak Pressure Plate
    FurnitureKey<PressurePlateFurnitureBlock> PRESSURE_PLATE = FurnitureKey.of(
            "pressure_plate",
            properties -> properties.forceSolidOn().noCollision().pushReaction(PushReaction.POPPED)
    );

    // Oak Sign
    FurnitureKey<StandingSignFurnitureBlock> SIGN = FurnitureKey.of(
            "sign",
            properties -> properties.forceSolidOn().noCollision(),
            properties -> properties.stacksTo(16).signText()
    );

    // Oak Hanging Sign
    FurnitureKey<CeilingHangingSignFurnitureBlock> HANGING_SIGN = FurnitureKey.of(
            "hanging_sign",
            properties -> properties.forceSolidOn().noCollision(),
            properties -> properties.stacksTo(16).signText()
    );

    // White Wool
    FurnitureKey<BaseFurnitureBlock> WOOL = FurnitureKey.of("wool");

    // White Carpet
    FurnitureKey<CarpetFurnitureBlock> CARPET = FurnitureKey.of("carpet");

    private static BlockBehaviour.Properties lit(BlockBehaviour.Properties properties) {
        return properties.lightLevel(blockState -> blockState.getValueOrElse(BlockStateProperties.LIT, false) ? 13 : 0);
    }

    private static BlockBehaviour.Properties bedBlock(BlockBehaviour.Properties properties) {
        return properties
                .mapColor(blockState -> blockState.getValueOrElse(BedBlock.PART, BedPart.HEAD) == BedPart.FOOT ? MapColor.SNOW : MapColor.WOOL)
                .bounceRestitution(.75F)
                .fallDistanceReduction(.5F)
                .noOcclusion()
                .pushReaction(PushReaction.POPPED);
    }
}
