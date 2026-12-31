package dev.apexstudios.fantasyfurniture.set;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;

public final class FurnitureVariants {
    private final Map<String, FurnitureSet> sets;

    FurnitureVariants(Map<String, FurnitureSet> sets) {
        this.sets = Collections.unmodifiableMap(sets);
    }

    public Set<String> variants() {
        return sets.keySet();
    }

    public Collection<FurnitureSet> sets() {
        return sets.values();
    }

    public Optional<FurnitureSet> set(String variant) {
        return Optional.ofNullable(sets.get(variant));
    }

    public Optional<ResourceKey<CreativeModeTab>> creativeModeTab(String variant) {
        return set(variant).map(FurnitureSet::creativeModeTab);
    }

    public <TEntry extends FurnitureEntry> Optional<TEntry> creativeModeTab(String variant, FurnitureKey<TEntry> key) {
        return set(variant).flatMap(set -> set.get(key));
    }
}
