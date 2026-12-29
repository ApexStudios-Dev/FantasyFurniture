package dev.apexstudios.fantasyfurniture.nordic;

import dev.apexstudios.fantasyfurniture.FurnitureRegistry;
import dev.apexstudios.fantasyfurniture.block.HorizontalFurnitureBlock;
import dev.apexstudios.registree.api.Registree;
import dev.apexstudios.registree.api.util.BlockRegistrations;
import dev.apexstudios.registree.api.util.ItemRegistrations;
import net.minecraft.world.item.BlockItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

@Mod(NordicFurnitureSet.ID)
public class NordicFurnitureSet {
    public static final String ID = "fantasyfurniture_nordic";
    public static final Registree REGISTREE = Registree.create(ID);

    public static final DeferredBlock<HorizontalFurnitureBlock> TEST_BENCH = BlockRegistrations.register(
            REGISTREE,
            "bench",
            HorizontalFurnitureBlock::new,
            FurnitureRegistry.PROPERTIES_MODIFIER
    );

    public static final DeferredBlock<HorizontalFurnitureBlock> TEST_BOOKSHELF = BlockRegistrations.register(
            REGISTREE,
            "bookshelf",
            HorizontalFurnitureBlock::new,
            FurnitureRegistry.PROPERTIES_MODIFIER
    );

    public static final DeferredItem<BlockItem> TEST_BENCH_ITEM = ItemRegistrations.registerSimpleForBlock(
            REGISTREE,
            TEST_BENCH
    );

    public static final DeferredItem<BlockItem> TEST_BOOKSHELF_ITEM = ItemRegistrations.registerSimpleForBlock(
            REGISTREE,
            TEST_BOOKSHELF
    );

    public NordicFurnitureSet(IEventBus modBus) {
        REGISTREE.register(modBus);
    }
}
