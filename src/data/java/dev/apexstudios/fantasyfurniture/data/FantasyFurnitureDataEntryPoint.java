package dev.apexstudios.fantasyfurniture.data;

import dev.apexstudios.fantasyfurniture.FantasyFurniture;
import net.minecraft.data.metadata.PackMetadataGenerator;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@Mod(value = FantasyFurniture.ID, dist = Dist.CLIENT)
public final class FantasyFurnitureDataEntryPoint {
    public FantasyFurnitureDataEntryPoint(IEventBus modBus) {
        modBus.addListener(GatherDataEvent.Client.class, event -> {
            event.addProvider(output -> PackMetadataGenerator.forFeaturePack(output, Component.literal("Fantasy's Furniture resources")));
            event.addProvider(FantasyFurnitureModelProvider::new);
            event.addProvider(FantasyFurnitureBlockTagsProvider::new);
        });
    }
}
