package dev.apexstudios.fantasyfurniture.set;

import java.util.Optional;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;

public interface FurnitureSetContext {
    WoodType woodType();

    default BlockSetType blockSetType() {
        return woodType().setType();
    }

    <TEntry extends FurnitureEntry> Optional<TEntry> get(FurnitureKey<TEntry> key);

    default Block requireBlock(FurnitureKey<?> key) {
        return get(key)
                .orElseThrow(() -> new IllegalStateException("Missing required block: " + key.name()))
                .primaryBlock()
                .value();
    }
}
