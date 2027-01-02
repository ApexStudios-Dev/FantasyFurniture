package dev.apexstudios.fantasyfurniture.data;

import dev.apexstudios.fantasyfurniture.set.FurnitureEntry;
import dev.apexstudios.fantasyfurniture.set.FurnitureKey;
import dev.apexstudios.fantasyfurniture.set.FurnitureSet;
import java.util.function.Function;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.tags.TagAppender;
import net.minecraft.tags.TagKey;

public interface FurnitureDatagenContext {
    record Model(
            FurnitureSet set,
            BlockModelGenerators blockModels,
            ItemModelGenerators itemModels
    ) {}

    record Tag<TRegistry>(
            FurnitureSet set,
            HolderLookup.Provider registries,
            Function<TagKey<TRegistry>, TagAppender<TRegistry>> tagGetter
    ) {
        public TagAppender<TRegistry> tag(TagKey<TRegistry> tag) {
            return tagGetter.apply(tag);
        }
    }

    @FunctionalInterface
    interface Action<TContext, TEntry extends FurnitureEntry> {
        void accept(TContext context, FurnitureKey<TEntry> key, TEntry entry);
    }
}
