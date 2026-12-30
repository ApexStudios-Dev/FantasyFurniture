package dev.apexstudios.fantasyfurniture.set;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class FurnitureKey<TEntry extends FurnitureEntry> {
    private static final Map<String, FurnitureKey<?>> KEYS = new ConcurrentHashMap<>();

    private final String name;

    private FurnitureKey(String name) {
        this.name = name;
    }

    public String name() {
        return name;
    }

    @Override
    public boolean equals(Object obj) {
        if(this == obj) {
            return true;
        }

        if(obj instanceof FurnitureKey<?> other) {
            return name.equals(other.name);
        }

        return false;
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }

    @Override
    public String toString() {
        return name;
    }

    @SuppressWarnings("unchecked")
    public static <TEntry extends FurnitureEntry> FurnitureKey<TEntry> of(String name) {
        return (FurnitureKey<TEntry>) KEYS.computeIfAbsent(name, FurnitureKey::new);
    }
}
