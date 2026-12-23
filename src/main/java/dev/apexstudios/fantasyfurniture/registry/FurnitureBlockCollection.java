package dev.apexstudios.fantasyfurniture.registry;

import com.mojang.datafixers.util.Either;
import dev.apexstudios.fantasyfurniture.block.IFurnitureBlock;
import dev.apexstudios.fantasyfurniture.registry.dye.DyeableFurniture;
import dev.apexstudios.fantasyfurniture.util.GenericGroup;
import dev.apexstudios.registree.api.Registree;
import dev.apexstudios.registree.api.util.CreativeModeTabRegistrations;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Group;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import org.jspecify.annotations.Nullable;

public final class FurnitureBlockCollection implements Group<FurnitureEntry<?>> {
    private final ResourceKey<CreativeModeTab> creativeModeTab;
    private final Map<FurnitureKey<?>, Either<? extends FurnitureEntry<?>, ? extends DyeableFurniture<?>>> entries;

    FurnitureBlockCollection(
            Registree registree,
            String creativeModeTabName,
            FurnitureKey<?> creativeModeTabIcon,
            Map<FurnitureKey<?>, Either<? extends FurnitureEntry<?>, ? extends DyeableFurniture<?>>> entries
    ) {
        this.entries = Collections.unmodifiableMap(entries);

        creativeModeTab = registerCreativeModeTab(registree, creativeModeTabName, this, creativeModeTabIcon);
    }

    public ResourceKey<CreativeModeTab> creativeModeTab() {
        return creativeModeTab;
    }

    public int size() {
        return entries.size();
    }

    public Set<FurnitureKey<?>> keySet() {
        return entries.keySet();
    }

    @SuppressWarnings("unchecked")
    private <TBlock extends Block & IFurnitureBlock> Optional<Either<FurnitureEntry<TBlock>, DyeableFurniture<TBlock>>> entry(FurnitureKey<TBlock> key) {
        return Optional.ofNullable((Either<FurnitureEntry<TBlock>, DyeableFurniture<TBlock>>) entries.get(key));
    }

    public void forEachWithColor(BiConsumer<@Nullable DyeColor, FurnitureEntry<?>> action) {
        for(var key : entries.keySet()) {
            entries.get(key)
                    .ifLeft(entry -> action.accept(null, entry))
                    .ifRight(dyeable -> dyeable.forEachWithColor(action::accept));
        }
    }

    public <TBlock extends Block & IFurnitureBlock> void forEach(FurnitureKey<TBlock> key, Consumer<FurnitureEntry<TBlock>> action) {
        entry(key).ifPresent(either -> either
                .ifLeft(action)
                .ifRight(dyeable -> dyeable.forEach(action))
        );
    }

    @Override
    public List<FurnitureEntry<?>> asList() {
        var result = new ArrayList<FurnitureEntry<?>>();
        forEach(result::add);
        return result;
    }

    @Override
    public void forEach(Consumer<FurnitureEntry<?>> consumer) {
        forEachWithColor((_, entry) -> consumer.accept(entry));
    }

    @Override
    public <U> Group<U> map(Function<FurnitureEntry<?>, U> mapper) {
        var stream = Stream.<FurnitureEntry<?>>builder();
        forEach(stream);
        return new GenericGroup<>(stream.build().map(mapper).toList());
    }

    public <TBlock extends Block & IFurnitureBlock> Optional<FurnitureEntry<TBlock>> get(FurnitureKey<TBlock> key) {
        return entry(key).map(either -> either.map(
                Function.identity(),
                DyeableFurniture::getDefault
        ));
    }

    public <TBlock extends Block & IFurnitureBlock> Optional<DeferredBlock<TBlock>> getBlock(FurnitureKey<TBlock> key) {
        return get(key).map(FurnitureEntry::block);
    }

    public Optional<DeferredItem<? extends Item>> getItem(FurnitureKey<?> key) {
        return get(key).map(FurnitureEntry::item);
    }

    public <TBlock extends Block & IFurnitureBlock> Optional<DyeableFurniture<TBlock>> getDyeable(FurnitureKey<TBlock> key) {
        return entry(key).flatMap(either -> either.right());
    }

    private static ResourceKey<CreativeModeTab> registerCreativeModeTab(
            Registree registree,
            String registryName,
            FurnitureBlockCollection collection,
            FurnitureKey<?> creativeModeTabIcon
    ) {
        return CreativeModeTabRegistrations.register(
                registree,
                registryName,
                () -> collection.getItem(creativeModeTabIcon).map(holder -> new ItemStack(holder.value())).orElse(ItemStack.EMPTY),
                output -> {
                    for(var key : collection.keySet()) {
                        collection.getItem(key).ifPresent(output::accept);
                    }
                }
        );
    }
}
