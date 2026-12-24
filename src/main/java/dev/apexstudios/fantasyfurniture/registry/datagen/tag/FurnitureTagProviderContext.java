package dev.apexstudios.fantasyfurniture.registry.datagen.tag;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.tags.TagAppender;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.tags.TagBuilder;
import net.minecraft.tags.TagKey;

public record FurnitureTagProviderContext<TRegistry>(
        TagsProvider<TRegistry> provider,
        HolderLookup.Provider registries
) {
    public TagBuilder rawBuilder(TagKey<TRegistry> tag) {
        return provider.getOrCreateRawBuilder(tag);
    }

    public TagBuilder rawBuilder(TagKey<TRegistry> tag, boolean replace) {
        return rawBuilder(tag).setReplace(replace);
    }

    public TagAppender<TRegistry> tag(TagKey<TRegistry> tag) {
        return TagAppender.forBuilder(rawBuilder(tag));
    }

    public TagAppender<TRegistry> tag(TagKey<TRegistry> tag, boolean replace) {
        return TagAppender.forBuilder(rawBuilder(tag, replace));
    }
}
