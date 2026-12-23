package dev.apexstudios.fantasyfurniture.registry;

import dev.apexstudios.fantasyfurniture.block.BaseFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.CarpetFurnitureBlock;
import net.minecraft.world.level.block.state.properties.WoodType;

public interface FurnitureBundles {
    FurnitureBundle SEATING = builder()
            .with(FurnitureKeys.CHAIR, FurnitureTypes.CHAIR)
            .with(FurnitureKeys.STOOL, FurnitureTypes.STOOL)
            .with(FurnitureKeys.BENCH, FurnitureTypes.BENCH)
            .with(FurnitureKeys.SOFA, FurnitureTypes.SOFA)
            .with(FurnitureKeys.CUSHION, FurnitureTypes.CUSHION)
            .build();

    FurnitureBundle BEDS = builder()
            .with(FurnitureKeys.BED_SINGLE, FurnitureTypes.BED_SINGLE)
            .with(FurnitureKeys.BED_DOUBLE, FurnitureTypes.BED_DOUBLE)
            .build();

    FurnitureBundle TABLES = builder()
            .with(FurnitureKeys.TABLE, FurnitureTypes.TABLE)
            .with(FurnitureKeys.DESK, FurnitureTypes.DESK)
            .with(FurnitureKeys.COUNTER, FurnitureTypes.COUNTER)
            .with(FurnitureKeys.SHELF, FurnitureTypes.SHELF)
            .build();

    FurnitureBundle STORAGE = builder()
            .with(FurnitureKeys.CHEST, FurnitureTypes.CHEST)
            .with(FurnitureKeys.DRAWER, FurnitureTypes.DRAWER)
            .with(FurnitureKeys.DRESSER, FurnitureTypes.DRESSER)
            .with(FurnitureKeys.BOOKSHELF, FurnitureTypes.BOOKSHELF)
            .with(FurnitureKeys.WARDROBE, FurnitureTypes.WARDROBE)
            .with(FurnitureKeys.LOCKBOX, FurnitureTypes.LOCKBOX)
            .with(FurnitureKeys.OVEN, FurnitureTypes.OVEN)
            .build();

    FurnitureBundle LIGHTING = builder()
            .with(FurnitureKeys.CHANDELIER, FurnitureTypes.CHANDELIER)
            .with(FurnitureKeys.FLOOR_LIGHT, FurnitureTypes.FLOOR_LIGHT)
            .with(FurnitureKeys.WALL_LIGHT, FurnitureTypes.WALL_LIGHT)
            .build();

    FurnitureBundle DOORS = builder()
            .with(FurnitureKeys.DOOR_SINGLE, FurnitureTypes.DOOR_SINGLE)
            .with(FurnitureKeys.DOOR_DOUBLE, FurnitureTypes.DOOR_DOUBLE)
            .build();

    FurnitureBundle PAINTINGS = builder()
            .with(FurnitureKeys.PAINTING_SMALL, FurnitureTypes.PAINTING_SMALL)
            .with(FurnitureKeys.PAINTING_WIDE, FurnitureTypes.PAINTING_WIDE)
            .build();

    FurnitureBundle STRUCTURAL_DECOR = builder()
            .with(DOORS)
            .with(PAINTINGS)
            .build();

    FurnitureBundle CORE = builder()
            .with(SEATING)
            .with(BEDS)
            .with(TABLES)
            .with(STORAGE)
            .with(LIGHTING)
            .with(STRUCTURAL_DECOR)
            .build();

    FurnitureBundle WOOL_SET = builder()
            .with(FurnitureKeys.WOOL, FurnitureTypes.simple(BaseFurnitureBlock::new))
            .with(FurnitureKeys.CARPET, FurnitureTypes.simple(CarpetFurnitureBlock::new))
            .build();

    FurnitureBundle OAK_WOOD_TYPE = woodType(WoodType.OAK);

    static FurnitureBundle woodType(WoodType woodType) {
        return builder()
                .with(FurnitureKeys.PLANKS, FurnitureTypes.PLANKS)
                .with(FurnitureKeys.STAIRS, FurnitureTypes.stairs(FurnitureKeys.PLANKS))
                .with(FurnitureKeys.SLAB, FurnitureTypes.SLAB)
                .with(FurnitureKeys.FENCE, FurnitureTypes.FENCE)
                .with(FurnitureKeys.FENCE_GATE, FurnitureTypes.fenceGate(woodType))
                .with(FurnitureKeys.TRAPDOOR, FurnitureTypes.trapDoor(woodType.setType()))
                .with(FurnitureKeys.PRESSURE_PLATE, FurnitureTypes.pressurePlate(woodType.setType()))
                .with(FurnitureKeys.SIGN, FurnitureTypes.sign(woodType))
                .with(FurnitureKeys.HANGING_SIGN, FurnitureTypes.hangingSign(woodType))
                .build();
    }

    static FurnitureBundle.Builder builder() {
        return FurnitureBundle.builder();
    }
}
