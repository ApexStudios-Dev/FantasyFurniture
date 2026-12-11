package dev.apexstudios.fantasyfurniture.decorations.data;

import dev.apexstudios.apexcore.api.block.Dyeable;
import dev.apexstudios.fantasyfurniture.decorations.common.DecorationsFurnitureModule;
import java.util.function.Function;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.tags.BlockItemTagsProvider;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockItemTagId;
import net.neoforged.neoforge.common.Tags;

class DFBlockItemTagsProvider extends BlockItemTagsProvider {
    DFBlockItemTagsProvider(Function<BlockItemTagId, CombinedAppender> tagSupplier) {
        super(tagSupplier);
    }

    @Override
    protected void run() {
        var dyeables = DecorationsFurnitureModule.REGISTREE
                .listElements(Registries.BLOCK)
                .filter(holder -> holder.value() instanceof Dyeable)
                .map(holder -> new BlockItemId(
                        holder.key(),
                        holder.value().asItem().builtInRegistryHolder().key()
                ))
                .toList();

        if(!dyeables.isEmpty()) {
            tag(Tags.BlockItems.DYED).addAll(dyeables);
        }

        tag(Tags.BlockItems.CHAINS).add(new BlockItemId(
                DecorationsFurnitureModule.BRONZE_CHAIN.key(),
                ResourceKey.create(Registries.ITEM, DecorationsFurnitureModule.BRONZE_CHAIN.getId())
        ));
    }
}
