package dev.apexstudios.fantasyfurniture.registry.datagen;

import com.google.common.collect.Multimap;
import com.google.common.collect.MultimapBuilder;
import com.google.common.collect.Multimaps;
import dev.apexstudios.fantasyfurniture.block.IFurnitureBlock;
import dev.apexstudios.fantasyfurniture.registry.FurnitureBlockCollection;
import dev.apexstudios.fantasyfurniture.registry.FurnitureEntry;
import dev.apexstudios.fantasyfurniture.registry.FurnitureKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

public sealed class FurnitureDatagenHandler<TContext> permits FurnitureDatagenTracker {
    private final Multimap<FurnitureKey<?>, Action<TContext, ?>> actions;
    private final @Nullable Action<TContext, ?> defaultAction;

    protected FurnitureDatagenHandler(Builder<TContext, ?> builder) {
        actions = Multimaps.unmodifiableMultimap(builder.actions);
        defaultAction = builder.defaultAction;
    }

    public void generate(TContext context, FurnitureSetDatagenConfig config) {
        var set = config.set();
        generate(context, null, set.blocks());
        set.variantSet().forEach(entry -> generate(context, entry.getKey(), entry.getValue()));
    }

    protected void generate(TContext context, @Nullable String variant, FurnitureBlockCollection blocks) {
        blocks.forEachWithColor((color, entry) -> generate(context, new Entry<>(variant, color, entry)));
    }

    @SuppressWarnings("unchecked")
    protected <TBlock extends Block & IFurnitureBlock> void generate(TContext context, Entry<TBlock> entry) {
        var actions = this.actions.get(entry.entry.key());

        if(actions.isEmpty()) {
            if(defaultAction != null) {
                ((Action<TContext, TBlock>) defaultAction).execute(context, entry);
            }
        } else {
            actions.forEach(action -> ((Action<TContext, TBlock>) action).execute(context, entry));
        }
    }

    public record Entry<TBlock extends Block & IFurnitureBlock>(
            @Nullable String variant,
            @Nullable DyeColor color,
            FurnitureEntry<TBlock> entry
    ) {}

    @FunctionalInterface
    public interface Action<TContext, TBlock extends Block & IFurnitureBlock> {
        void execute(TContext context, Entry<TBlock> entry);
    }

    public static sealed class Builder<TContext, TBuilder extends Builder<TContext, TBuilder>> permits FurnitureDatagenTracker.Builder {
        private final Multimap<FurnitureKey<?>, Action<TContext, ?>> actions = MultimapBuilder.hashKeys().linkedHashSetValues().build();
        private @Nullable Action<TContext, ?> defaultAction = null;

        Builder() {}

        @SuppressWarnings("unchecked")
        public TBuilder withDefaultAction(@Nullable Action<TContext, ?> defaultAction) {
            this.defaultAction = defaultAction;
            return (TBuilder) this;
        }

        @SuppressWarnings("unchecked")
        public <TBlock extends Block & IFurnitureBlock> TBuilder addAction(FurnitureKey<TBlock> key, Action<TContext, TBlock> action) {
            actions.put(key, action);
            return (TBuilder) this;
        }

        @SuppressWarnings("unchecked")
        public TBuilder removeActions(FurnitureKey<?> key) {
            actions.removeAll(key);
            return (TBuilder) this;
        }

        public <TBlock extends Block & IFurnitureBlock> TBuilder replaceActions(FurnitureKey<TBlock> key, Action<TContext, TBlock> action) {
            return removeActions(key).addAction(key, action);
        }

        @SuppressWarnings("unchecked")
        public TBuilder clearActions() {
            actions.clear();
            return (TBuilder) this;
        }

        public FurnitureDatagenHandler<TContext> build() {
            return new FurnitureDatagenHandler<>(this);
        }
    }
}
