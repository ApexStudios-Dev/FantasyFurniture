package dev.apexstudios.fantasyfurniture.data;

import com.google.gson.JsonObject;
import dev.apexstudios.fantasyfurniture.block.FurnitureBase;
import dev.apexstudios.fantasyfurniture.set.FurnitureSet;
import dev.apexstudios.fantasyfurniture.util.FurnitureModelHelper;
import java.util.ArrayList;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;

final class FurnitureVariantModelProvider implements DataProvider {
    private final String namespace;
    private final PackOutput.PathProvider pathProvider;
    private final Collection<FurnitureSet> sets;

    FurnitureVariantModelProvider(PackOutput output, Collection<FurnitureSet> sets) {
        this.pathProvider = output.createPathProvider(PackOutput.Target.DATA_PACK, FurnitureModelHelper.FOLDER);
        this.sets = sets;

        namespace = output.getModIdOrThrow();
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        var futures = new ArrayList<CompletableFuture<?>>();

        sets.forEach(set -> {
            var particleTexture = Identifier.fromNamespaceAndPath(namespace, "block/" + set.id() + "_particle");

            set.entries().forEach((key, entry) -> {
                for(var block : entry.blocks()) {
                    if(!(block.value() instanceof FurnitureBase)) {
                        continue;
                    }

                    var childId = FurnitureModelHelper.getModelId(block);

                    var textures = new JsonObject();
                    textures.addProperty(key.name(), childId.withPrefix("block/").toString());
                    textures.addProperty("particle", particleTexture.toString());

                    var root = new JsonObject();
                    root.addProperty("parent", childId.withPath(key.name()).toString());
                    root.add("textures", textures);

                    futures.add(DataProvider.saveStable(output, root, pathProvider.json(childId)));
                }
            });
        });

        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    @Override
    public String getName() {
        return "Furniture Variant Models";
    }
}
