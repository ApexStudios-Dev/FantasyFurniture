package dev.apexstudios.fantasyfurniture;

import dev.apexstudios.fantasyfurniture.registry.FurnitureBlockCollection;
import dev.apexstudios.fantasyfurniture.registry.FurnitureSet;
import java.util.List;
import net.minecraft.client.color.block.BlockTintSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

@Mod(value = FantasyFurniture.ID, dist = Dist.CLIENT)
public final class FantasyFurnitureClientEntryPoint {
    public FantasyFurnitureClientEntryPoint(IEventBus modBus) {
        modBus.addListener(RegisterColorHandlersEvent.BlockTintSources.class, event -> {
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
