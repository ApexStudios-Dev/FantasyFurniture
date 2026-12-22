package dev.apexstudios.fantasyfurniture.registry;

import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

public interface FurnitureRegistrationContext {
    String identifier();

    String resolveName(String suffix);

    default String resolveName(FurnitureKey<?> key) {
        return resolveName(key.name());
    }

    <TBlock extends Block> Optional<FurnitureEntry<TBlock>> get(FurnitureKey<TBlock> key);

    default <TBlock extends Block> Optional<DeferredBlock<TBlock>> getBlock(FurnitureKey<TBlock> key) {
        return get(key).map(FurnitureEntry::block);
    }

    default Optional<DeferredItem<? extends Item>> getItem(FurnitureKey<?> key) {
        return get(key).map(FurnitureEntry::item);
    }

    default BlockState defaultBlockStateOf(FurnitureKey<?> key) {
        return getBlock(key)
                .orElseThrow(() -> new IllegalStateException("Missing required block '" + key.name() + "' in furniture set '" + identifier() + '\''))
                .value()
                .defaultBlockState();
    }

    void registerAuxiliary(FurnitureKey<?> key, Supplier<? extends Block> additional);
}
