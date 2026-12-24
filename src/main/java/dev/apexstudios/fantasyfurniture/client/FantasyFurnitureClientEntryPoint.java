package dev.apexstudios.fantasyfurniture.client;

import dev.apexstudios.fantasyfurniture.FantasyFurniture;
import dev.apexstudios.fantasyfurniture.client.model.SplitModelLoader;
import dev.apexstudios.fantasyfurniture.registry.FurnitureBlockCollection;
import dev.apexstudios.fantasyfurniture.registry.FurnitureSet;
import dev.apexstudios.registree.api.util.Registrations;
import java.util.List;
import net.minecraft.client.color.block.BlockTintSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.registries.NeoForgeClientRegistries;

@Mod(value = FantasyFurniture.ID, dist = Dist.CLIENT)
public final class FantasyFurnitureClientEntryPoint {
    static {
        Registrations.register(
                FantasyFurniture.REGISTREE,
                NeoForgeClientRegistries.Keys.UNBAKED_MODEL_LOADER,
                SplitModelLoader.ID,
                _ -> SplitModelLoader.INSTANCE
        );
    }

    public FantasyFurnitureClientEntryPoint() {
        FantasyFurniture.REGISTREE.events().addListener(RegisterColorHandlersEvent.BlockTintSources.class, event -> {
            for(var set : FurnitureSet.allSets()) {
                set.forEach(blocks -> registerCollectionTints(event, blocks));
            }
        });
    }

    private void registerCollectionTints(
            RegisterColorHandlersEvent.BlockTintSources event,
            FurnitureBlockCollection blocks
    ) {
        for(var key : blocks.keySet()) {
            blocks.getDyeable(key).ifPresent(dyeable -> {
                var tints = List.<BlockTintSource>of(dyeable::getTintColor);
                dyeable.forEach(entry -> event.register(tints, entry.block().value()));
            });
        }
    }
}
