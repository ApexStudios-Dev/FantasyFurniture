package dev.apexstudios.fantasyfurniture.util;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.world.level.block.Group;

// TODO: Move upstream?
public record GenericGroup<T>(List<T> entries) implements Group<T> {
    public GenericGroup {
        entries = List.copyOf(entries);
    }

    @Override
    public List<T> asList() {
        return entries;
    }

    @Override
    public void forEach(Consumer<T> consumer) {
        entries.forEach(consumer);
    }

    @Override
    public <U> Group<U> map(Function<T, U> mapper) {
        return new GenericGroup<>(entries.stream().map(mapper).toList());
    }
}
