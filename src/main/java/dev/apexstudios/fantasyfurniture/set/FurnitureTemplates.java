package dev.apexstudios.fantasyfurniture.set;

import dev.apexstudios.fantasyfurniture.FurnitureRegistry;
import java.util.function.Function;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

public interface FurnitureTemplates {
    FurnitureSetTemplate WOOL = FurnitureSetTemplate.builder()
            .with(
                    FurnitureKeys.WOOL,
                    FurnitureRegistrar.simple(Block::new),
                    properties -> properties
                            .mapColor(MapColor.SNOW)
                            .instrument(NoteBlockInstrument.GUITAR)
                            .strength(.8F)
                            .sound(BlockSoundSets.WOOL)
                            .ignitedByLava(),
                    properties -> properties.cookingFuel(ContextIntProviders.COOKING_TIME_WOOL)
            )
            .with(
                    FurnitureKeys.CARPET,
                    FurnitureRegistrar.simple(CarpetBlock::new),
                    properties -> properties
                            .mapColor(MapColor.SNOW)
                            .strength(.1F)
                            .sound(BlockSoundSets.WOOL)
                            .ignitedByLava(),
                    properties -> properties
                            .dispensed(DispenseBehaviorIds.EQUIPMENT)
                            .cookingFuel(ContextIntProviders.COOKING_TIME_WOOL_CARPETS)
            )
            .build();

    FurnitureSetTemplate CORE_FURNITURE = FurnitureSetTemplate.builder()
            .with(FurnitureKeys.CHAIR, FurnitureRegistrar.block(), FurnitureRegistry.PROPERTIES_MODIFIER)
            .with(FurnitureKeys.STOOL, FurnitureRegistrar.block(), FurnitureRegistry.PROPERTIES_MODIFIER)
            .with(FurnitureKeys.BENCH, FurnitureRegistrar.block(), FurnitureRegistry.PROPERTIES_MODIFIER)
            .with(FurnitureKeys.SOFA, FurnitureRegistrar.block(), FurnitureRegistry.PROPERTIES_MODIFIER)
            .with(FurnitureKeys.CUSHION, FurnitureRegistrar.block(), FurnitureRegistry.PROPERTIES_MODIFIER)
            .with(FurnitureKeys.TABLE, FurnitureRegistrar.block(), FurnitureRegistry.PROPERTIES_MODIFIER)
            .with(FurnitureKeys.DESK, FurnitureRegistrar.block(), FurnitureRegistry.PROPERTIES_MODIFIER)
            .with(FurnitureKeys.COUNTER, FurnitureRegistrar.block(), FurnitureRegistry.PROPERTIES_MODIFIER)
            .with(FurnitureKeys.SHELF, FurnitureRegistrar.block(), FurnitureRegistry.PROPERTIES_MODIFIER)
            .with(FurnitureKeys.CHEST, FurnitureRegistrar.block(), FurnitureRegistry.PROPERTIES_MODIFIER)
            .with(FurnitureKeys.DRAWER, FurnitureRegistrar.block(), FurnitureRegistry.PROPERTIES_MODIFIER)
            .with(FurnitureKeys.DRESSER, FurnitureRegistrar.block(), FurnitureRegistry.PROPERTIES_MODIFIER)
            .with(FurnitureKeys.BOOKSHELF, FurnitureRegistrar.block(), FurnitureRegistry.PROPERTIES_MODIFIER)
            .with(FurnitureKeys.WARDROBE, FurnitureRegistrar.block(), FurnitureRegistry.PROPERTIES_MODIFIER)
            .with(FurnitureKeys.LOCKBOX, FurnitureRegistrar.block(), FurnitureRegistry.PROPERTIES_MODIFIER)
            .with(
                    FurnitureKeys.OVEN,
                    FurnitureRegistrar.block(),
                    properties -> FurnitureRegistry.PROPERTIES_MODIFIER.apply(properties)
                            .lightLevel(state -> state.getValueOrElse(BlockStateProperties.LIT, false) ? 13 : 0)
            )
            .with(
                    FurnitureKeys.BED_SINGLE,
                    FurnitureRegistrar.block(),
                    properties -> FurnitureRegistry.PROPERTIES_MODIFIER.apply(properties)
                            .sound(BlockSoundSets.WOOD)
                            .strength(.2F)
                            .bounceRestitution(.75F)
                            .fallDistanceReduction(.5F)
                            .pushReaction(PushReaction.POPPED)
            )
            .with(
                    FurnitureKeys.BED_DOUBLE,
                    FurnitureRegistrar.block(),
                    properties -> FurnitureRegistry.PROPERTIES_MODIFIER.apply(properties)
                            .sound(BlockSoundSets.WOOD)
                            .strength(.2F)
                            .bounceRestitution(.75F)
                            .fallDistanceReduction(.5F)
                            .pushReaction(PushReaction.POPPED)
            )
            .with(
                    FurnitureKeys.CHANDELIER,
                    FurnitureRegistrar.block(),
                    properties -> FurnitureRegistry.PROPERTIES_MODIFIER.apply(properties)
                            .lightLevel(_ -> 14)
            )
            .with(
                    FurnitureKeys.FLOOR_LIGHT,
                    FurnitureRegistrar.block(),
                    properties -> FurnitureRegistry.PROPERTIES_MODIFIER.apply(properties)
                            .lightLevel(_ -> 14)
            )
            .with(
                    FurnitureKeys.WALL_LIGHT,
                    FurnitureRegistrar.block(),
                    properties -> FurnitureRegistry.PROPERTIES_MODIFIER.apply(properties)
                            .lightLevel(_ -> 14)
                            .noCollision()
                            .instabreak()
                            .pushReaction(PushReaction.POPPED)
            )
            .with(
                    FurnitureKeys.PAINTING_SMALL,
                    FurnitureRegistrar.block(),
                    FurnitureRegistry.PROPERTIES_MODIFIER
            )
            .with(
                    FurnitureKeys.PAINTING_WIDE,
                    FurnitureRegistrar.block(),
                    FurnitureRegistry.PROPERTIES_MODIFIER
            )
            .build();

    FurnitureSetTemplate WOODEN = FurnitureSetTemplate.builder()
            .baseBlockProperties(props -> props
                    .mapColor(MapColor.WOOD)
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(2F, 3F)
                    .sound(BlockSoundSets.WOOD)
                    .ignitedByLava()
            )
            .baseItemProperties(properties -> properties.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS))
            .baseBlockSetType(BlockSetType.DEFAULT_WOOD)
            .baseWoodType(WoodType.OAK)
            .withTemplate(CORE_FURNITURE)
            .withTemplate(buildingBlocks(FurnitureKeys.PLANKS))
            .overrideBlockProperties(FurnitureKeys.DOOR_SINGLE, props -> props.strength(3F))
            .overrideBlockProperties(FurnitureKeys.DOOR_DOUBLE, props -> props.strength(3F))
            .overrideItemProperties(FurnitureKeys.DOOR_SINGLE, props -> props.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_LARGE))
            .overrideItemProperties(FurnitureKeys.DOOR_DOUBLE, props -> props.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_LARGE))
            .overrideItemProperties(FurnitureKeys.BED_SINGLE, props -> props.stacksTo(1))
            .overrideItemProperties(FurnitureKeys.BED_DOUBLE, props -> props.stacksTo(1))
            .overrideBlockProperties(FurnitureKeys.TRAPDOOR, props -> props.strength(3F))
            .overrideItemProperties(FurnitureKeys.SLAB, properties -> properties.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS))
            .overrideItemProperties(FurnitureKeys.SIGN, properties -> properties.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_LARGE))
            .overrideItemProperties(FurnitureKeys.HANGING_SIGN, properties -> properties.cookingFuel(ContextIntProviders.COOKING_TIME_HANGING_SIGNS))
            .withTemplate(WOOL)
            .build();

    FurnitureSetTemplate STONE = FurnitureSetTemplate.builder()
            .baseBlockProperties(properties -> properties
                    .mapColor(MapColor.STONE)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .strength(1.5F, 6F)
                    .sound(BlockSoundSets.STONE)
            )
            .baseBlockSetType(BlockSetType.STONE)
            .baseWoodType(new WoodType("stone", BlockSetType.STONE, BlockSoundSets.STONE, BlockSoundSets.STONE, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundEvents.IRON_TRAPDOOR_OPEN))
            .withTemplate(CORE_FURNITURE)
            .withTemplate(buildingBlocks(FurnitureKeys.BRICKS))
            .overrideBlockProperties(FurnitureKeys.DOOR_SINGLE, props -> props.strength(5F))
            .overrideBlockProperties(FurnitureKeys.DOOR_DOUBLE, props -> props.strength(5F))
            .overrideItemProperties(FurnitureKeys.BED_SINGLE, props -> props.stacksTo(1))
            .overrideItemProperties(FurnitureKeys.BED_DOUBLE, props -> props.stacksTo(1))
            .overrideAllBlockProperties(BlockBehaviour.Properties::requiresCorrectToolForDrops)
            .withTemplate(WOOL)
            .build();

    FurnitureSetTemplate BONE = STONE
            .derive()
            .replaceBaseBlockProperties(props -> props
                    .mapColor(MapColor.SAND)
                    .instrument(NoteBlockInstrument.XYLOPHONE)
                    .strength(2F, 2F)
                    .sound(BlockSoundSets.BONE_BLOCK)
            )
            .baseBlockSetType(new BlockSetType(
                    true, true, true,
                    BlockSetType.PressurePlateSensitivity.EVERYTHING,
                    BlockSoundSets.BONE_BLOCK,
                    SoundEvents.WOODEN_DOOR_CLOSE, SoundEvents.WOODEN_DOOR_OPEN,
                    SoundEvents.WOODEN_TRAPDOOR_CLOSE, SoundEvents.WOODEN_TRAPDOOR_OPEN,
                    SoundEvents.WOODEN_PRESSURE_PLATE_CLICK_OFF, SoundEvents.WOODEN_PRESSURE_PLATE_CLICK_ON,
                    SoundEvents.WOODEN_BUTTON_CLICK_OFF, SoundEvents.WOODEN_BUTTON_CLICK_ON
            ))
            .modifyWoodType(w -> new WoodType(w.name(), w.setType(), BlockSoundSets.BONE_BLOCK, BlockSoundSets.BONE_BLOCK, SoundEvents.FENCE_GATE_CLOSE, SoundEvents.FENCE_GATE_OPEN))
            .build();

    static FurnitureSetTemplate buildingBlocks(FurnitureKey<FurnitureEntry.Simple<Block>> baseKey) {
        return FurnitureSetTemplate.builder()
                .with(baseKey, FurnitureRegistrar.simple(Block::new))
                .with(
                        FurnitureKeys.DOOR_SINGLE,
                        FurnitureRegistrar.block(),
                        properties -> FurnitureRegistry.PROPERTIES_MODIFIER.apply(properties)
                                .pushReaction(PushReaction.POPPED)
                )
                .with(
                        FurnitureKeys.DOOR_DOUBLE,
                        FurnitureRegistrar.block(),
                        properties -> FurnitureRegistry.PROPERTIES_MODIFIER.apply(properties)
                                .pushReaction(PushReaction.POPPED)
                )
                .withContextual(context -> new FurnitureSetTemplate.Spec<>(
                        FurnitureKeys.STAIRS,
                        FurnitureRegistrar.simple(properties -> new StairBlock(context.requireBlock(baseKey).defaultBlockState(), properties)),
                        properties -> properties.isViewBlocking(Blocks.NEAR_PLANE_INTERSECTS_OUTLINE),
                        Function.identity()
                ))
                .with(
                        FurnitureKeys.SLAB,
                        FurnitureRegistrar.simple(SlabBlock::new),
                        properties -> properties.isViewBlocking(Blocks.NEAR_PLANE_INTERSECTS_OUTLINE)
                )
                .with(
                        FurnitureKeys.FENCE,
                        FurnitureRegistrar.simple(FenceBlock::new),
                        BlockBehaviour.Properties::forceSolidOn
                )
                .withContextual(context -> new FurnitureSetTemplate.Spec<>(
                        FurnitureKeys.FENCE_GATE,
                        FurnitureRegistrar.simple(properties -> new FenceGateBlock(context.woodType(), properties)),
                        BlockBehaviour.Properties::forceSolidOn,
                        Function.identity()
                ))
                .withContextual(context -> new FurnitureSetTemplate.Spec<>(
                        FurnitureKeys.TRAPDOOR,
                        FurnitureRegistrar.simple(properties -> new TrapDoorBlock(context.blockSetType(), properties)),
                        props -> props.noOcclusion().isValidSpawn(Blocks::never),
                        Function.identity()
                ))
                .withContextual(context -> new FurnitureSetTemplate.Spec<>(
                        FurnitureKeys.PRESSURE_PLATE,
                        FurnitureRegistrar.simple(properties -> new PressurePlateBlock(context.blockSetType(), properties)),
                        props -> props.forceSolidOn().noCollision().pushReaction(PushReaction.POPPED).strength(.5F),
                        Function.identity()
                ))
                .withContextual(context -> new FurnitureSetTemplate.Spec<>(
                        FurnitureKeys.SIGN,
                        FurnitureRegistrar.sign(context.woodType()),
                        properties -> properties.forceSolidOn().noCollision().strength(1F),
                        props -> props.stacksTo(16).signText()
                ))
                .withContextual(context -> new FurnitureSetTemplate.Spec<>(
                        FurnitureKeys.HANGING_SIGN,
                        FurnitureRegistrar.hangingSign(context.woodType()),
                        properties -> properties.forceSolidOn().noCollision().strength(1F),
                        props -> props.stacksTo(16).signText()
                ))
                .build();
    }
}
