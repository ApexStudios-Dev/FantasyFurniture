package dev.apexstudios.fantasyfurniture.registry.datagen.model;

import dev.apexstudios.fantasyfurniture.block.IFurnitureBlock;
import dev.apexstudios.fantasyfurniture.registry.FurnitureEntry;
import dev.apexstudios.fantasyfurniture.registry.FurnitureKey;
import dev.apexstudios.fantasyfurniture.registry.FurnitureKeys;
import dev.apexstudios.fantasyfurniture.registry.datagen.FurnitureSetDatagenConfig;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

public final class FurnitureModelHandlers {
    private static final Map<FurnitureKey<?>, FurnitureBlockModelHandler<?>> HANDLERS = new ConcurrentHashMap<>();

    public static <TBlock extends Block & IFurnitureBlock> void register(
            FurnitureKey<TBlock> key,
            FurnitureBlockModelHandler<TBlock> handler
    ) {
        HANDLERS.put(key, handler);
    }

    public static void generate(
            BlockModelGenerators blockModels,
            ItemModelGenerators itemModels,
            FurnitureSetDatagenConfig config
    ) {
        var set = config.set();

        set.blocks().forEachWithColor((color, entry) -> generate(
                blockModels,
                itemModels,
                null,
                color,
                entry
        ));

        for(var variant : set.variantSet()) {
            variant.getValue().forEachWithColor((color, entry) -> generate(
                    blockModels,
                    itemModels,
                    variant.getKey(),
                    color,
                    entry
            ));
        }
    }

    @SuppressWarnings("unchecked")
    private static <TBlock extends Block & IFurnitureBlock> void generate(
            BlockModelGenerators blockModels,
            ItemModelGenerators itemModels,
            @Nullable String variant,
            @Nullable DyeColor color,
            FurnitureEntry<TBlock> entry
    ) {
        var handler = (FurnitureBlockModelHandler<TBlock>) HANDLERS.get(entry.key());

        if(handler != null) {
            handler.generate(blockModels, itemModels, variant, color, entry);
        }
    }

    public static void registerDefault() {
        register(FurnitureKeys.CHAIR, FurnitureModels.customSimpleModel());
        register(FurnitureKeys.STOOL, FurnitureModels.customSimpleModel());
        register(FurnitureKeys.BENCH, FurnitureModels.customSimpleModel());
        register(FurnitureKeys.SOFA, FurnitureModels.customSimpleModel());
        register(FurnitureKeys.CUSHION, FurnitureModels.customSimpleModel());
        register(FurnitureKeys.BED_SINGLE, FurnitureModels.customSimpleModel());
        register(FurnitureKeys.BED_DOUBLE, FurnitureModels.customSimpleModel());
        register(FurnitureKeys.TABLE, FurnitureModels.customSimpleModel());
        register(FurnitureKeys.DESK, FurnitureModels.customSimpleModel());
        register(FurnitureKeys.COUNTER, FurnitureModels.customSimpleModel());
        register(FurnitureKeys.SHELF, FurnitureModels.customSimpleModel());
        register(FurnitureKeys.CHEST, FurnitureModels.customSimpleModel());
        register(FurnitureKeys.DRAWER, FurnitureModels.customSimpleModel());
        register(FurnitureKeys.DRESSER, FurnitureModels.customSimpleModel());
        register(FurnitureKeys.BOOKSHELF, FurnitureModels.customSimpleModel());
        register(FurnitureKeys.WARDROBE, FurnitureModels.customSimpleModel());
        register(FurnitureKeys.LOCKBOX, FurnitureModels.customSimpleModel());
        register(FurnitureKeys.OVEN, FurnitureModels.customSimpleModel());
        register(FurnitureKeys.CHANDELIER, FurnitureModels.customSimpleModel());
        register(FurnitureKeys.FLOOR_LIGHT, FurnitureModels.customSimpleModel());
        register(FurnitureKeys.WALL_LIGHT, FurnitureModels.customSimpleModel());
        register(FurnitureKeys.DOOR_SINGLE, FurnitureModels.customSimpleModel());
        register(FurnitureKeys.DOOR_DOUBLE, FurnitureModels.customSimpleModel());
        register(FurnitureKeys.PAINTING_SMALL, FurnitureModels.customSimpleModel());
        register(FurnitureKeys.PAINTING_WIDE, FurnitureModels.customSimpleModel());

        register(FurnitureKeys.PLANKS, FurnitureModels.texturedCubeAll());
        register(FurnitureKeys.BRICKS, FurnitureModels.texturedCubeAll());
        register(FurnitureKeys.STAIRS, FurnitureModels.stairs(FurnitureKeys.PLANKS));
        register(FurnitureKeys.SLAB, FurnitureModels.slab(FurnitureKeys.PLANKS));
        register(FurnitureKeys.FENCE, FurnitureModels.fence(FurnitureKeys.PLANKS));
        register(FurnitureKeys.FENCE_GATE, FurnitureModels.fenceGate(FurnitureKeys.PLANKS));
        register(FurnitureKeys.PRESSURE_PLATE, FurnitureModels.pressurePlate(FurnitureKeys.PLANKS));
        register(FurnitureKeys.TRAPDOOR, FurnitureModels.customHorizontalModel());
        register(FurnitureKeys.SIGN, FurnitureModels.sign(FurnitureKeys.PLANKS));
        register(FurnitureKeys.HANGING_SIGN, FurnitureModels.hangingSign(FurnitureKeys.PLANKS));

        register(FurnitureKeys.WOOL, FurnitureModels.texturedCubeAll());
        register(FurnitureKeys.CARPET, FurnitureModels.carpet(FurnitureKeys.WOOL));
    }
}
