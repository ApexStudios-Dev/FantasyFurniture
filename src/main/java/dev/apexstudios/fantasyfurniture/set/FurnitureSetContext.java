package dev.apexstudios.fantasyfurniture.set;

import java.util.Optional;
import net.minecraft.world.level.block.Block;

public interface FurnitureSetContext {
    <TEntry extends FurnitureEntry> Optional<TEntry> get(FurnitureKey<TEntry> key);

    default Block requireBlock(FurnitureKey<?> key) {
        return get(key)
                .orElseThrow(() -> new IllegalStateException("Missing required block: " + key.name()))
                .primaryBlock()
                .value();
    }
}
