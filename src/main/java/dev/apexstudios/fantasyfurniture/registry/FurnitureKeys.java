package dev.apexstudios.fantasyfurniture.registry;

import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

public interface FurnitureKeys {
    // Defaults assume wooden
    FurnitureKey<Block> CHAIR = FurnitureKey.of(
            "chair",
            FurnitureKeys::furnitureBase,
            FurnitureKeys::woodenItem
    );

    FurnitureKey<Block> STOOL = FurnitureKey.of(
            "stool",
            FurnitureKeys::furnitureBase,
            FurnitureKeys::woodenItem
    );

    FurnitureKey<Block> BENCH = FurnitureKey.of(
            "bench",
            FurnitureKeys::furnitureBase,
            FurnitureKeys::woodenItem
    );

    FurnitureKey<Block> SOFA = FurnitureKey.of(
            "sofa",
            FurnitureKeys::furnitureBase,
            FurnitureKeys::woodenItem
    );

    FurnitureKey<Block> CUSHION = FurnitureKey.of(
            "cushion",
            FurnitureKeys::furnitureBase,
            FurnitureKeys::woodenItem
    );

    FurnitureKey<Block> BED_SINGLE = FurnitureKey.of(
            "bed_single",
            FurnitureKeys::bedBlock,
            FurnitureKeys::woodenItem
    );

    FurnitureKey<Block> BED_DOUBLE = FurnitureKey.of(
            "bed_double",
            FurnitureKeys::bedBlock,
            FurnitureKeys::woodenItem
    );

    FurnitureKey<Block> TABLE = FurnitureKey.of(
            "table",
            FurnitureKeys::furnitureBase,
            FurnitureKeys::woodenItem
    );

    FurnitureKey<Block> DESK = FurnitureKey.of(
            "desk",
            FurnitureKeys::furnitureBase,
            FurnitureKeys::woodenItem
    );

    FurnitureKey<Block> COUNTER = FurnitureKey.of(
            "counter",
            FurnitureKeys::furnitureBase,
            FurnitureKeys::woodenItem
    );

    FurnitureKey<Block> SHELF = FurnitureKey.of(
            "shelf",
            FurnitureKeys::furnitureBase,
            FurnitureKeys::woodenItem
    );

    FurnitureKey<Block> CHEST = FurnitureKey.of(
            "chest",
            FurnitureKeys::furnitureBase,
            FurnitureKeys::woodenItem
    );

    FurnitureKey<Block> DRAWER = FurnitureKey.of(
            "drawer",
            FurnitureKeys::furnitureBase,
            FurnitureKeys::woodenItem
    );

    FurnitureKey<Block> DRESSER = FurnitureKey.of(
            "dresser",
            FurnitureKeys::furnitureBase,
            FurnitureKeys::woodenItem
    );

    FurnitureKey<Block> BOOKSHELF = FurnitureKey.of(
            "bookshelf",
            FurnitureKeys::furnitureBase,
            FurnitureKeys::woodenItem
    );

    FurnitureKey<Block> WARDROBE = FurnitureKey.of(
            "wardrobe",
            FurnitureKeys::furnitureBase,
            FurnitureKeys::woodenItem
    );

    FurnitureKey<Block> LOCKBOX = FurnitureKey.of(
            "lockbox",
            FurnitureKeys::furnitureBase,
            FurnitureKeys::woodenItem
    );

    FurnitureKey<Block> OVEN = FurnitureKey.of(
            "oven",
            FurnitureKeys::furnitureLit,
            FurnitureKeys::woodenItem
    );

    FurnitureKey<Block> CHANDELIER = FurnitureKey.of(
            "chandelier",
            properties -> properties
                    .lightLevel(_ -> 14),
            FurnitureKeys::woodenItem
    );

    FurnitureKey<Block> FLOOR_LIGHT = FurnitureKey.of(
            "floor_light",
            properties -> furnitureBase(properties)
                    /*.lightLevel()*/, // TODO: Lit for top portion of multiblock
            FurnitureKeys::woodenItem
    );

    FurnitureKey<Block> WALL_LIGHT = FurnitureKey.of(
            "wall_light",
            properties -> furnitureBase(properties)
                    .lightLevel(_ -> 14)
                    .noCollision()
                    .instabreak()
                    .pushReaction(PushReaction.POPPED),
            FurnitureKeys::woodenItem
    );

    FurnitureKey<Block> DOOR_SINGLE = FurnitureKey.of(
            "door_single",
            FurnitureKeys::furnitureBase,
            FurnitureKeys::woodenItem
    );

    FurnitureKey<Block> DOOR_DOUBLE = FurnitureKey.of(
            "door_double",
            FurnitureKeys::furnitureBase,
            FurnitureKeys::woodenItem
    );

    FurnitureKey<Block> PAINTING_SMALL = FurnitureKey.of(
            "painting_small",
            FurnitureKeys::furnitureBase,
            FurnitureKeys::woodenItem
    );

    FurnitureKey<Block> PAINTING_WIDE = FurnitureKey.of(
            "painting_wide",
            FurnitureKeys::furnitureBase,
            FurnitureKeys::woodenItem
    );

    // Oak Planks
    FurnitureKey<Block> PLANKS = FurnitureKey.of(
            "planks",
            FurnitureKeys::oakPlanks,
            FurnitureKeys::woodenItem
    );

    // Oak Stairs
    FurnitureKey<StairBlock> STAIRS = FurnitureKey.of(
            "stairs",
            properties -> oakPlanks(properties).isViewBlocking(Blocks.NEAR_PLANE_INTERSECTS_OUTLINE),
            FurnitureKeys::woodenItem
    );

    // Oak Slab
    FurnitureKey<SlabBlock> SLAB = FurnitureKey.of(
            "slab",
            properties -> oakPlanks(properties).isViewBlocking(Blocks.NEAR_PLANE_INTERSECTS_OUTLINE),
            properties -> properties.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS)
    );

    // Oak Fence
    FurnitureKey<FenceBlock> FENCE = FurnitureKey.of(
            "fence",
            properties -> oakPlanks(properties).forceSolidOn(),
            FurnitureKeys::woodenItem
    );

    // Oak Fence Gate
    FurnitureKey<FenceGateBlock> FENCE_GATE = FurnitureKey.of(
            "fence_gate",
            properties -> oakPlanks(properties).forceSolidOn(),
            FurnitureKeys::woodenItem
    );

    // Oak TrapDoor
    FurnitureKey<TrapDoorBlock> TRAPDOOR = FurnitureKey.of(
            "trapdoor",
            properties -> oakPlanks(properties).strength(3F).noOcclusion().isValidSpawn(Blocks::never),
            FurnitureKeys::woodenItem
    );

    // Oak Pressure Plate
    FurnitureKey<PressurePlateBlock> PRESSURE_PLATE = FurnitureKey.of(
            "pressure_plate",
            properties -> oakPlanks(properties).forceSolidOn().noCollision().strength(.5F).pushReaction(PushReaction.POPPED),
            FurnitureKeys::woodenItem
    );

    // Oak Sign
    FurnitureKey<StandingSignBlock> SIGN = FurnitureKey.of(
            "sign",
            properties -> oakPlanks(properties).forceSolidOn().noCollision().strength(1F),
            properties -> properties.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_LARGE).stacksTo(16).signText()
    );

    // Oak Hanging Sign
    FurnitureKey<CeilingHangingSignBlock> HANGING_SIGN = FurnitureKey.of(
            "hanging_sign",
            properties -> oakPlanks(properties).forceSolidOn().noCollision().strength(1F),
            properties -> properties.cookingFuel(ContextIntProviders.COOKING_TIME_HANGING_SIGNS).stacksTo(16).signText()
    );

    // White Wool
    FurnitureKey<Block> WOOL = FurnitureKey.of(
            "wool",
            properties -> properties.mapColor(MapColor.SNOW).instrument(NoteBlockInstrument.GUITAR).strength(.8F).sound(BlockSoundSets.WOOL).ignitedByLava(),
            properties -> properties.cookingFuel(ContextIntProviders.COOKING_TIME_WOOL)
    );

    // White Carpet
    FurnitureKey<CarpetBlock> CARPET = FurnitureKey.of(
            "carpet",
            properties -> properties.mapColor(MapColor.SNOW).strength(.1F).sound(BlockSoundSets.WOOL).ignitedByLava(),
            properties -> properties.dispensed(DispenseBehaviorIds.EQUIPMENT).cookingFuel(ContextIntProviders.COOKING_TIME_WOOL_CARPETS)
    );

    private static BlockBehaviour.Properties oakPlanks(BlockBehaviour.Properties properties) {
        return properties.mapColor(MapColor.WOOD)
                .instrument(NoteBlockInstrument.BASS)
                .strength(2F, 3F)
                .sound(BlockSoundSets.WOOD)
                .ignitedByLava();
    }

    private static BlockBehaviour.Properties furnitureBase(BlockBehaviour.Properties properties) {
        return oakPlanks(properties).noOcclusion();
    }

    private static BlockBehaviour.Properties furnitureLit(BlockBehaviour.Properties properties) {
        return furnitureBase(properties).lightLevel(blockState -> blockState.getValueOrElse(BlockStateProperties.LIT, false) ? 13 : 0);
    }

    private static BlockBehaviour.Properties bedBlock(BlockBehaviour.Properties properties) {
        return properties
                .mapColor(blockState -> blockState.getValueOrElse(BedBlock.PART, BedPart.HEAD) == BedPart.FOOT ? MapColor.SNOW : MapColor.WOOL)
                .strength(.2F)
                .bounceRestitution(.75F)
                .fallDistanceReduction(.5F)
                .noOcclusion()
                .ignitedByLava()
                .pushReaction(PushReaction.POPPED);
    }

    private static Item.Properties woodenItem(Item.Properties properties) {
        return properties.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS);
    }
}
