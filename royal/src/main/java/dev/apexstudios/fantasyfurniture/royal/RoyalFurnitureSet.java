package dev.apexstudios.fantasyfurniture.royal;

import dev.apexstudios.fantasyfurniture.set.FurnitureKeys;
import dev.apexstudios.fantasyfurniture.set.FurnitureSet;
import dev.apexstudios.fantasyfurniture.set.FurnitureTemplates;
import dev.apexstudios.registree.api.Registree;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(RoyalFurnitureSet.ID)
public class RoyalFurnitureSet {
    public static final String ID = "fantasyfurniture_royal";
    public static final Registree REGISTREE = Registree.create(ID);
    public static final FurnitureSet FURNITURE_SET = FurnitureTemplates.STONE
            .derive()
            .baseBlockProperties(props -> props.mapColor(MapColor.GOLD))
            .overrideBlockProperties(FurnitureKeys.CHAIR, props -> props.instrument(NoteBlockInstrument.GUITAR).sound(BlockSoundSets.WOOL))
            .overrideBlockProperties(FurnitureKeys.STOOL, props -> props.instrument(NoteBlockInstrument.GUITAR).sound(BlockSoundSets.WOOL))
            .overrideBlockProperties(FurnitureKeys.BENCH, props -> props.instrument(NoteBlockInstrument.GUITAR).sound(BlockSoundSets.WOOL))
            .overrideBlockProperties(FurnitureKeys.SOFA, props -> props.instrument(NoteBlockInstrument.GUITAR).sound(BlockSoundSets.WOOL))
            .overrideBlockProperties(FurnitureKeys.CUSHION, props -> props.instrument(NoteBlockInstrument.GUITAR).sound(BlockSoundSets.WOOL))
            .overrideBlockProperties(FurnitureKeys.TABLE, props -> props.instrument(NoteBlockInstrument.GUITAR).sound(BlockSoundSets.WOOL))
            .overrideBlockProperties(FurnitureKeys.DESK, props -> props.instrument(NoteBlockInstrument.GUITAR).sound(BlockSoundSets.WOOL))
            .overrideBlockProperties(FurnitureKeys.COUNTER, props -> props.instrument(NoteBlockInstrument.GUITAR).sound(BlockSoundSets.WOOL))
            .overrideBlockProperties(FurnitureKeys.SHELF, props -> props.instrument(NoteBlockInstrument.GUITAR).sound(BlockSoundSets.WOOL))
            .overrideBlockProperties(FurnitureKeys.CHEST, props -> props.instrument(NoteBlockInstrument.GUITAR).sound(BlockSoundSets.WOOL))
            .overrideBlockProperties(FurnitureKeys.DRAWER, props -> props.instrument(NoteBlockInstrument.GUITAR).sound(BlockSoundSets.WOOL))
            .overrideBlockProperties(FurnitureKeys.DRESSER, props -> props.instrument(NoteBlockInstrument.GUITAR).sound(BlockSoundSets.WOOL))
            .overrideBlockProperties(FurnitureKeys.BOOKSHELF, props -> props.instrument(NoteBlockInstrument.GUITAR).sound(BlockSoundSets.WOOL))
            .overrideBlockProperties(FurnitureKeys.WARDROBE, props -> props.instrument(NoteBlockInstrument.GUITAR).sound(BlockSoundSets.WOOL))
            .overrideBlockProperties(FurnitureKeys.LOCKBOX, props -> props.instrument(NoteBlockInstrument.GUITAR).sound(BlockSoundSets.WOOL))
            .build()
            .bake(REGISTREE, "royal");

    public RoyalFurnitureSet(IEventBus modBus) {
        REGISTREE.register(modBus);
    }
}
