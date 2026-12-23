package dev.apexstudios.fantasyfurniture.registry;

import dev.apexstudios.fantasyfurniture.block.IFurnitureBlock;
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

    <TBlock extends Block & IFurnitureBlock> Optional<FurnitureEntry<TBlock>> get(FurnitureKey<TBlock> key);

    default <TBlock extends Block & IFurnitureBlock> Optional<DeferredBlock<TBlock>> getBlock(FurnitureKey<TBlock> key) {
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

    // Only to be called from within block factories
    FurnitureBlockCollection getBlockCollection();

    interface Delegate extends FurnitureRegistrationContext {
        FurnitureRegistrationContext delegate();

        @Override
        default String identifier() {
            return delegate().identifier();
        }

        @Override
        default String resolveName(String suffix) {
            return delegate().resolveName(suffix);
        }

        @Override
        default String resolveName(FurnitureKey<?> key) {
            return delegate().resolveName(key);
        }

        @Override
        default <TBlock extends Block & IFurnitureBlock> Optional<FurnitureEntry<TBlock>> get(FurnitureKey<TBlock> key) {
            return delegate().get(key);
        }

        @Override
        default <TBlock extends Block & IFurnitureBlock> Optional<DeferredBlock<TBlock>> getBlock(FurnitureKey<TBlock> key) {
            return delegate().getBlock(key);
        }

        @Override
        default Optional<DeferredItem<? extends Item>> getItem(FurnitureKey<?> key) {
            return delegate().getItem(key);
        }

        @Override
        default BlockState defaultBlockStateOf(FurnitureKey<?> key) {
            return delegate().defaultBlockStateOf(key);
        }

        @Override
        default void registerAuxiliary(FurnitureKey<?> key, Supplier<? extends Block> additional) {
            delegate().registerAuxiliary(key, additional);
        }

        @Override
        default FurnitureBlockCollection getBlockCollection() {
            return delegate().getBlockCollection();
        }
    }
}
