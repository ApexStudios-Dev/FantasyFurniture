package dev.apexstudios.fantasyfurniture.registry.datagen.datamap;

import dev.apexstudios.fantasyfurniture.block.IFurnitureBlock;
import dev.apexstudios.fantasyfurniture.registry.FurnitureEntry;
import dev.apexstudios.fantasyfurniture.registry.FurnitureKey;
import dev.apexstudios.fantasyfurniture.registry.FurnitureKeys;
import dev.apexstudios.fantasyfurniture.registry.datagen.FurnitureSetDatagenConfig;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FireBlock;
import net.neoforged.neoforge.common.data.DataMapProvider;
import net.neoforged.neoforge.registries.datamaps.builtin.Flammable;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

public final class FurnitureDataMapHandlers {
    private static final Map<FurnitureKey<?>, List<FurnitureDataMapHandler<?>>> HANDLERS = new ConcurrentHashMap<>();

    public static <TBlock extends Block & IFurnitureBlock> void register(
            FurnitureKey<TBlock> key,
            FurnitureDataMapHandler<TBlock> handler
    ) {
        HANDLERS.computeIfAbsent(key, _ -> new LinkedList<>()).add(handler);
    }

    public static void registerFlammable(FurnitureKey<?> key, int igniteOdds, int burnOdds) {
        register(key, (provider, _, _, entry) -> provider
                .builder(NeoForgeDataMaps.FLAMMABLE)
                .add(entry.blockId(), new Flammable(igniteOdds, burnOdds), false)
        );
    }

    public static void generate(
            DataMapProvider provider,
            HolderLookup.Provider registries,
            FurnitureSetDatagenConfig config
    ) {
        config.set().forEachWithColor((color, entry) -> generate(
                provider,
                registries,
                color,
                entry
        ));
    }

    @SuppressWarnings("unchecked")
    private static <TBlock extends Block & IFurnitureBlock> void generate(
            DataMapProvider provider,
            HolderLookup.Provider registries,
            @Nullable DyeColor color,
            FurnitureEntry<TBlock> entry
    ) {
        var handlers = HANDLERS.get(entry.key());

        if(handlers == null || handlers.isEmpty()) {
            return;
        }

        for(var handler : handlers) {
            ((FurnitureDataMapHandler<TBlock>) handler).generate(provider, registries, color, entry);
        }
    }

    @ApiStatus.Internal
    public static void registerDefault() {
        registerFlammable(FurnitureKeys.CHAIR, FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM);
        registerFlammable(FurnitureKeys.STOOL, FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM);
        registerFlammable(FurnitureKeys.BENCH, FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM);
        registerFlammable(FurnitureKeys.SOFA, FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM);
        registerFlammable(FurnitureKeys.CUSHION, FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM);
        registerFlammable(FurnitureKeys.BED_SINGLE, FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM);
        registerFlammable(FurnitureKeys.BED_DOUBLE, FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM);
        registerFlammable(FurnitureKeys.TABLE, FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM);
        registerFlammable(FurnitureKeys.DESK, FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM);
        registerFlammable(FurnitureKeys.COUNTER, FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM);
        registerFlammable(FurnitureKeys.SHELF, FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM);
        registerFlammable(FurnitureKeys.CHEST, FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM);
        registerFlammable(FurnitureKeys.DRAWER, FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM);
        registerFlammable(FurnitureKeys.DRESSER, FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM);
        registerFlammable(FurnitureKeys.BOOKSHELF, FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM);
        registerFlammable(FurnitureKeys.WARDROBE, FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM);
        registerFlammable(FurnitureKeys.LOCKBOX, FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM);
        // registerFlammable(FurnitureKeys.OVEN, FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM);
        // registerFlammable(FurnitureKeys.CHANDELIER, FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM);
        // registerFlammable(FurnitureKeys.FLOOR_LIGHT, FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM);
        // registerFlammable(FurnitureKeys.WALL_LIGHT, FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM);
        // registerFlammable(FurnitureKeys.DOOR_SINGLE, FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM);
        // registerFlammable(FurnitureKeys.DOOR_DOUBLE, FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM);
        // registerFlammable(FurnitureKeys.PAINTING_SMALL, FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM);
        // registerFlammable(FurnitureKeys.PAINTING_WIDE, FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM);
        registerFlammable(FurnitureKeys.PLANKS, FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM);
        registerFlammable(FurnitureKeys.STAIRS, FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM);
        registerFlammable(FurnitureKeys.SLAB, FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM);
        registerFlammable(FurnitureKeys.FENCE, FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM);
        registerFlammable(FurnitureKeys.FENCE_GATE, FireBlock.IGNITE_HARD, FireBlock.BURN_MEDIUM);
        // registerFlammable(FurnitureKeys.TRAPDOOR, , );
        // registerFlammable(FurnitureKeys.PRESSURE_PLATE, , );
        // registerFlammable(FurnitureKeys.SIGN, , );
        // registerFlammable(FurnitureKeys.HANGING_SIGN, , );
        registerFlammable(FurnitureKeys.WOOL, FireBlock.IGNITE_EASY, FireBlock.BURN_EASY);
        registerFlammable(FurnitureKeys.CARPET, FireBlock.IGNITE_INSTANT, FireBlock.BURN_MEDIUM);
    }
}
