package dev.apexstudios.fantasyfurniture.registry;

import dev.apexstudios.fantasyfurniture.block.BaseFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.CarpetFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.IFurnitureBlock;
import java.util.function.Function;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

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
            .with(
                    FurnitureKeys.WOOL,
                    FurnitureTypes.simple(BaseFurnitureBlock::new),
                    properties -> properties.mapColor(MapColor.SNOW).instrument(NoteBlockInstrument.GUITAR).strength(.8F).sound(BlockSoundSets.WOOL).ignitedByLava(),
                    properties ->  properties.cookingFuel(ContextIntProviders.COOKING_TIME_WOOL)
            )
            .with(
                    FurnitureKeys.CARPET,
                    FurnitureTypes.simple(CarpetFurnitureBlock::new),
                    properties -> properties.mapColor(MapColor.SNOW).strength(.1F).sound(BlockSoundSets.WOOL).ignitedByLava(),
                    properties -> properties.dispensed(DispenseBehaviorIds.EQUIPMENT).cookingFuel(ContextIntProviders.COOKING_TIME_WOOL_CARPETS)
            )
            .build();

    static <TBlock extends Block & IFurnitureBlock> FurnitureBundle.Builder vanillaBlockSet(
            FurnitureKey<TBlock> baseBlock,
            FurnitureType<TBlock> baseBlockType,
            WoodType woodType
    ) {
        return builder()
                .with(baseBlock, baseBlockType)
                .with(FurnitureKeys.STAIRS, FurnitureTypes.stairs(baseBlock))
                .with(FurnitureKeys.SLAB, FurnitureTypes.SLAB)
                .with(FurnitureKeys.FENCE, FurnitureTypes.FENCE)
                .with(FurnitureKeys.FENCE_GATE, FurnitureTypes.fenceGate(woodType))
                .with(FurnitureKeys.TRAPDOOR, FurnitureTypes.trapDoor(woodType.setType()))
                .with(FurnitureKeys.PRESSURE_PLATE, FurnitureTypes.pressurePlate(woodType.setType()))
                .with(FurnitureKeys.SIGN, FurnitureTypes.sign(woodType))
                .with(FurnitureKeys.HANGING_SIGN, FurnitureTypes.hangingSign(woodType));
    }

    static FurnitureBundle.Builder baseBricks(WoodType woodType) {
        return stoneLike(FurnitureKeys.BRICKS, FurnitureTypes.BRICKS, woodType);
    }

    static FurnitureBundle.Builder baseWooden(WoodType woodType) {
        return wooden(FurnitureKeys.PLANKS, FurnitureTypes.PLANKS, woodType);
    }

    static <TBlock extends Block & IFurnitureBlock> FurnitureBundle.Builder stoneLike(
            FurnitureKey<TBlock> baseBlock,
            FurnitureType<TBlock> baseBlockType,
            WoodType woodType
    ) {
        return vanillaBlockSet(baseBlock, baseBlockType, woodType)
                .baseBlockProperties(properties -> properties
                        .mapColor(MapColor.STONE)
                        .instrument(NoteBlockInstrument.BASEDRUM)
                        .strength(1.5F, 6F)
                        .sound(BlockSoundSets.STONE)
                )
                .baseItemProperties(properties -> properties);
    }

    static <TBlock extends Block & IFurnitureBlock> FurnitureBundle.Builder wooden(
            FurnitureKey<TBlock> baseBlock,
            FurnitureType<TBlock> baseBlockType,
            WoodType woodType
    ) {
        return vanillaBlockSet(baseBlock, baseBlockType, woodType)
                .baseBlockProperties(properties -> properties
                        .mapColor(MapColor.WOOD)
                        .instrument(NoteBlockInstrument.BASS)
                        .strength(2F, 3F)
                        .sound(BlockSoundSets.WOOD)
                        .ignitedByLava()
                )
                .baseItemProperties(properties -> properties.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS))
                .with(FurnitureKeys.SLAB, FurnitureTypes.SLAB, Function.identity(), properties ->  properties.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS))
                .with(FurnitureKeys.SIGN, FurnitureTypes.sign(woodType), Function.identity(), properties ->  properties.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_LARGE))
                .with(FurnitureKeys.HANGING_SIGN, FurnitureTypes.hangingSign(woodType), Function.identity(), properties ->  properties.cookingFuel(ContextIntProviders.COOKING_TIME_HANGING_SIGNS));
    }

    static FurnitureBundle.Builder builder() {
        return FurnitureBundle.builder();
    }
}
