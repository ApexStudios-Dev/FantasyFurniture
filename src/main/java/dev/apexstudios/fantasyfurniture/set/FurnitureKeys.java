package dev.apexstudios.fantasyfurniture.set;

import dev.apexstudios.fantasyfurniture.block.FurnitureBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;

public interface FurnitureKeys {
    FurnitureKey<FurnitureEntry.Simple<FurnitureBlock>> CHAIR = FurnitureKey.of("chair");
    FurnitureKey<FurnitureEntry.Simple<FurnitureBlock>> STOOL = FurnitureKey.of("stool");
    FurnitureKey<FurnitureEntry.Simple<FurnitureBlock>> BENCH = FurnitureKey.of("bench");
    FurnitureKey<FurnitureEntry.Simple<FurnitureBlock>> SOFA = FurnitureKey.of("sofa");
    FurnitureKey<FurnitureEntry.Simple<FurnitureBlock>> CUSHION = FurnitureKey.of("cushion");
    FurnitureKey<FurnitureEntry.Simple<FurnitureBlock>> TABLE = FurnitureKey.of("table");
    FurnitureKey<FurnitureEntry.Simple<FurnitureBlock>> DESK = FurnitureKey.of("desk");
    FurnitureKey<FurnitureEntry.Simple<FurnitureBlock>> COUNTER = FurnitureKey.of("counter");
    FurnitureKey<FurnitureEntry.Simple<FurnitureBlock>> SHELF = FurnitureKey.of("shelf");
    FurnitureKey<FurnitureEntry.Simple<FurnitureBlock>> CHEST = FurnitureKey.of("chest");
    FurnitureKey<FurnitureEntry.Simple<FurnitureBlock>> DRAWER = FurnitureKey.of("drawer");
    FurnitureKey<FurnitureEntry.Simple<FurnitureBlock>> DRESSER = FurnitureKey.of("dresser");
    FurnitureKey<FurnitureEntry.Simple<FurnitureBlock>> BOOKSHELF = FurnitureKey.of("bookshelf");
    FurnitureKey<FurnitureEntry.Simple<FurnitureBlock>> WARDROBE = FurnitureKey.of("wardrobe");
    FurnitureKey<FurnitureEntry.Simple<FurnitureBlock>> LOCKBOX = FurnitureKey.of("lockbox");
    FurnitureKey<FurnitureEntry.Simple<FurnitureBlock>> OVEN = FurnitureKey.of("oven");
    FurnitureKey<FurnitureEntry.Simple<FurnitureBlock>> DOOR_SINGLE = FurnitureKey.of("door_single");
    FurnitureKey<FurnitureEntry.Simple<FurnitureBlock>> DOOR_DOUBLE = FurnitureKey.of("door_double");
    FurnitureKey<FurnitureEntry.Simple<FurnitureBlock>> BED_SINGLE = FurnitureKey.of("bed_single");
    FurnitureKey<FurnitureEntry.Simple<FurnitureBlock>> BED_DOUBLE = FurnitureKey.of("bed_double");


    FurnitureKey<FurnitureEntry.Simple<FurnitureBlock>> CHANDELIER = FurnitureKey.of("chandelier");
    FurnitureKey<FurnitureEntry.Simple<FurnitureBlock>> FLOOR_LIGHT = FurnitureKey.of("floor_light");
    FurnitureKey<FurnitureEntry.Simple<FurnitureBlock>> WALL_LIGHT = FurnitureKey.of("wall_light");

    FurnitureKey<FurnitureEntry.Simple<FurnitureBlock>> PAINTING_SMALL = FurnitureKey.of("painting_small");
    FurnitureKey<FurnitureEntry.Simple<FurnitureBlock>> PAINTING_WIDE = FurnitureKey.of("painting_wide");

    FurnitureKey<FurnitureEntry.Simple<Block>> PLANKS = FurnitureKey.of("planks");
    FurnitureKey<FurnitureEntry.Simple<Block>> BRICKS = FurnitureKey.of("bricks");
    FurnitureKey<FurnitureEntry.Simple<StairBlock>> STAIRS = FurnitureKey.of("stairs");
    FurnitureKey<FurnitureEntry.Simple<SlabBlock>> SLAB = FurnitureKey.of("slab");
    FurnitureKey<FurnitureEntry.Simple<FenceBlock>> FENCE = FurnitureKey.of("fence");
    FurnitureKey<FurnitureEntry.Simple<FenceGateBlock>> FENCE_GATE = FurnitureKey.of("fence_gate");
    FurnitureKey<FurnitureEntry.Simple<TrapDoorBlock>> TRAPDOOR = FurnitureKey.of("trapdoor");
    FurnitureKey<FurnitureEntry.Simple<PressurePlateBlock>> PRESSURE_PLATE = FurnitureKey.of("pressure_plate");
    FurnitureKey<FurnitureEntry.Sign> SIGN = FurnitureKey.of("sign");
    FurnitureKey<FurnitureEntry.HangingSign> HANGING_SIGN = FurnitureKey.of("hanging_sign");

    FurnitureKey<FurnitureEntry.Simple<Block>> WOOL = FurnitureKey.of("wool");
    FurnitureKey<FurnitureEntry.Simple<CarpetBlock>> CARPET = FurnitureKey.of("carpet");
}
