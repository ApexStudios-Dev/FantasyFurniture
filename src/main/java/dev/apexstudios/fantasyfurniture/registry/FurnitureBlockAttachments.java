package dev.apexstudios.fantasyfurniture.registry;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public final class FurnitureBlockAttachments {
    private static final Map<FurnitureKey<?>, List<Supplier<? extends Block>>> EXTRA_BLOCKS = new ConcurrentHashMap<>();

    public static void attachBlock(FurnitureKey<?> key, Supplier<? extends Block> block) {
        EXTRA_BLOCKS.computeIfAbsent(key, _ -> new CopyOnWriteArrayList<>()).add(block);
    }

    public static Block[] collectAllBlocks(FurnitureKey<?>... keys) {
        var result = new ArrayList<Block>();

        for(var key : keys) {
            for(var set : FurnitureSet.allSets()) {
                set.blocks().forEach(key, entry -> result.add(entry.block().value()));

                for(var variant : set.variantSet()) {
                    variant.getValue().forEach(key, entry -> result.add(entry.block().value()));
                }
            }

            var extras = EXTRA_BLOCKS.get(key);

            if(extras == null || extras.isEmpty()) {
                continue;
            }

            for(var extra : extras) {
                result.add(extra.get());
            }
        }

        return result.toArray(Block[]::new);
    }

    public static void post(IEventBus modBus) {
        modBus.post(new AttachFurnitureBlocksEvent());
    }
}
