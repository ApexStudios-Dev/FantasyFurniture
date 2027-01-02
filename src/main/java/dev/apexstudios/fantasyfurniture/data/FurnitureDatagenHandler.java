package dev.apexstudios.fantasyfurniture.data;

import dev.apexstudios.fantasyfurniture.set.FurnitureEntry;
import dev.apexstudios.fantasyfurniture.set.FurnitureKey;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.jspecify.annotations.Nullable;

final class FurnitureDatagenHandler<TContext> {
    private final FurnitureDatagenContext.@Nullable Action<TContext, FurnitureEntry> defaultAction;
    private final Map<FurnitureKey<?>, FurnitureDatagenContext.@Nullable Action<TContext, ?>> overrides;

    private FurnitureDatagenHandler(Builder<TContext> builder) {
        this.defaultAction = builder.defaultAction;
        this.overrides = Collections.unmodifiableMap(new HashMap<>(builder.overrides));
    }

    @SuppressWarnings("unchecked")
    <TEntry extends FurnitureEntry> void run(TContext context, FurnitureKey<TEntry> key, TEntry entry) {
        if(overrides.containsKey(key)) {
            var action = (FurnitureDatagenContext.Action<TContext, TEntry>) overrides.get(key);
            if(action != null) {
                action.accept(context, key, entry);
            }
            return;
        }

        if(defaultAction != null) {
            defaultAction.accept(context, (FurnitureKey<FurnitureEntry>) key, entry);
        }
    }

    static final class Builder<TContext> {
        private FurnitureDatagenContext.@Nullable Action<TContext, FurnitureEntry> defaultAction;
        private final Map<FurnitureKey<?>, FurnitureDatagenContext.@Nullable Action<TContext, ?>> overrides = new HashMap<>();

        Builder() {}

        Builder(FurnitureDatagenHandler<TContext> parent) {
            this.defaultAction = parent.defaultAction;
            this.overrides.putAll(parent.overrides);
        }

        void defaultAction(FurnitureDatagenContext.@Nullable Action<TContext, FurnitureEntry> action) {
            this.defaultAction = action;
        }

        <TEntry extends FurnitureEntry> void override(FurnitureKey<TEntry> key, FurnitureDatagenContext.@Nullable Action<TContext, TEntry> action) {
            overrides.put(key, action);
        }

        void merge(FurnitureDatagenHandler<TContext> other) {
            overrides.putAll(other.overrides);
        }

        FurnitureDatagenHandler<TContext> build() {
            return new FurnitureDatagenHandler<>(this);
        }
    }
}
