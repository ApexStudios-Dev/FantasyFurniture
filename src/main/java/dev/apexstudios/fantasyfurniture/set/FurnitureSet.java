package dev.apexstudios.fantasyfurniture.set;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;

public final class FurnitureSet {
    private static final Map<String, FurnitureSet> SETS = new LinkedHashMap<>();

    private final String id;
    private final ResourceKey<CreativeModeTab> creativeModeTab;
    private final Map<FurnitureKey<?>, FurnitureEntry> entries;
    private final WoodType woodType;

    FurnitureSet(
            String id,
            ResourceKey<CreativeModeTab> creativeModeTab,
            Map<FurnitureKey<?>, FurnitureEntry> entries,
            WoodType woodType
    ) {
        this.id = id;
        this.creativeModeTab = creativeModeTab;
        this.entries = Collections.unmodifiableMap(entries);
        this.woodType = woodType;

        SETS.put(id, this);
    }

    public String id() {
        return id;
    }

    public ResourceKey<CreativeModeTab> creativeModeTab() {
        return creativeModeTab;
    }

    public WoodType woodType() {
        return woodType;
    }

    public BlockSetType blockSetType() {
        return woodType.setType();
    }

    public Map<FurnitureKey<?>, FurnitureEntry> entries() {
        return entries;
    }

    @SuppressWarnings("unchecked")
    public <TEntry extends FurnitureEntry> Optional<TEntry> get(FurnitureKey<TEntry> key) {
        return Optional.ofNullable((TEntry) entries.get(key));
    }

    public static Collection<FurnitureSet> allSets() {
        return Collections.unmodifiableCollection(SETS.values());
    }
}
