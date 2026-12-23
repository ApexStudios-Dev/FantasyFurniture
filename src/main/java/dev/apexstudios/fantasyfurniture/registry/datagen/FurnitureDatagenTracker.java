package dev.apexstudios.fantasyfurniture.registry.datagen;

import com.google.common.collect.Multimap;
import com.google.common.collect.MultimapBuilder;
import com.google.common.collect.Multimaps;
import dev.apexstudios.fantasyfurniture.block.IFurnitureBlock;
import dev.apexstudios.fantasyfurniture.registry.FurnitureKey;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.world.level.block.Block;
import org.apache.commons.lang3.function.TriConsumer;

// TODO: Come up with a better name
public final class FurnitureDatagenTracker<TContext, TEntry> extends FurnitureDatagenHandler<TContext> {
    private final Multimap<FurnitureKey<?>, TEntry> entries;
    private final Set<TEntry> global;
    private final TriConsumer<TContext, TEntry, Entry<?>> generator;

    private FurnitureDatagenTracker(Builder<TContext, TEntry> builder) {
        super(builder);

        entries = Multimaps.unmodifiableMultimap(builder.entries);
        global = Collections.unmodifiableSet(builder.global);
        generator = builder.generator;
    }

    @Override
    protected <TBlock extends Block & IFurnitureBlock> void generate(TContext context, Entry<TBlock> entry) {
        var toProcess = new LinkedHashSet<>(global);
        toProcess.addAll(this.entries.get(entry.entry().key()));
        toProcess.forEach(e -> generator.accept(context, e, entry));

        super.generate(context, entry);
    }

    public static final class Builder<TContext, TEntry> extends FurnitureDatagenHandler.Builder<TContext, Builder<TContext, TEntry>> {
        private final Multimap<FurnitureKey<?>, TEntry> entries = MultimapBuilder.hashKeys().linkedHashSetValues().build();
        private final Set<TEntry> global = new HashSet<>();
        private final TriConsumer<TContext, TEntry, Entry<?>> generator;

        Builder(TriConsumer<TContext, TEntry, Entry<?>> generator) {
            this.generator = generator;
        }

        public Builder<TContext, TEntry> addGlobal(TEntry global) {
            this.global.add(global);
            return this;
        }

        public Builder<TContext, TEntry> removeGlobal(TEntry global) {
            this.global.remove(global);
            return this;
        }

        public Builder<TContext, TEntry> clearGlobal() {
            global.clear();
            return this;
        }

        public Builder<TContext, TEntry> add(FurnitureKey<?> key, TEntry entry) {
            entries.put(key, entry);
            return this;
        }

        public Builder<TContext, TEntry> remove(FurnitureKey<?> key, TEntry entry) {
            entries.remove(key, entry);
            return this;
        }

        public Builder<TContext, TEntry> clear(FurnitureKey<?> key) {
            entries.removeAll(key);
            return this;
        }

        public Builder<TContext, TEntry> replace(FurnitureKey<?> key, TEntry entry) {
            return clear(key).add(key, entry);
        }

        public FurnitureDatagenTracker<TContext, TEntry> build() {
            return new FurnitureDatagenTracker<>(this);
        }
    }
}
