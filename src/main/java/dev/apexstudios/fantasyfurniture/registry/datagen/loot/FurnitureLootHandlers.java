package dev.apexstudios.fantasyfurniture.registry.datagen.loot;

import dev.apexstudios.fantasyfurniture.block.IFurnitureBlock;
import dev.apexstudios.fantasyfurniture.registry.FurnitureEntry;
import dev.apexstudios.fantasyfurniture.registry.FurnitureKey;
import dev.apexstudios.fantasyfurniture.registry.FurnitureKeys;
import dev.apexstudios.fantasyfurniture.registry.datagen.FurnitureSetDatagenConfig;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

public final class FurnitureLootHandlers {
    private static final Map<FurnitureKey<?>, FurnitureBlockLootHandler<?>> HANDLERS = new ConcurrentHashMap<>();

    public static <TBlock extends Block & IFurnitureBlock> void register(
            FurnitureKey<TBlock> key,
            FurnitureBlockLootHandler<TBlock> handler
    ) {
        HANDLERS.put(key, handler);
    }

    public static void generate(
            FurnitureBlockLootProvider provider,
            FurnitureSetDatagenConfig config
    ) {
        config.set().forEachWithColor((color, entry) -> generate(
                provider,
                color,
                entry
        ));
    }

    @SuppressWarnings("unchecked")
    private static <TBlock extends Block & IFurnitureBlock> void generate(
            FurnitureBlockLootProvider provider,
            @Nullable DyeColor color,
            FurnitureEntry<TBlock> entry
    ) {
        var handler = (FurnitureBlockLootHandler<TBlock>) HANDLERS.get(entry.key());

        if(handler == null) {
            provider.dropSelf(entry.block().value());
        } else {
            handler.generate(provider, color, entry);
        }
    }

    @ApiStatus.Internal
    public static void registerDefault() {
        // Multi-part blocks (only primary part drops the item)
        register(FurnitureKeys.BED_SINGLE, FurnitureLoot.singlePartCondition(BlockStateProperties.BED_PART, BedPart.FOOT));
        register(FurnitureKeys.BED_DOUBLE, FurnitureLoot.singlePartCondition(BlockStateProperties.BED_PART, BedPart.FOOT));
        register(FurnitureKeys.DOOR_SINGLE, FurnitureLoot.singlePartCondition(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER));
        register(FurnitureKeys.DOOR_DOUBLE, FurnitureLoot.singlePartCondition(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER));

        // Slabs
        register(FurnitureKeys.SLAB, FurnitureLoot.slab());

        // Storage containers (preserve name/contents components)
        register(FurnitureKeys.CHEST, FurnitureLoot.container());
        register(FurnitureKeys.DRAWER, FurnitureLoot.container());
        register(FurnitureKeys.DRESSER, FurnitureLoot.container());
        register(FurnitureKeys.WARDROBE, FurnitureLoot.container());
        register(FurnitureKeys.LOCKBOX, FurnitureLoot.container());
        register(FurnitureKeys.OVEN, FurnitureLoot.container());
    }
}
