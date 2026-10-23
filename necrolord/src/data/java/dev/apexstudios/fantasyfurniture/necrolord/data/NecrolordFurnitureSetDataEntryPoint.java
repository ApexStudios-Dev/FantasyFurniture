package dev.apexstudios.fantasyfurniture.necrolord.data;

import dev.apexstudios.fantasyfurniture.necrolord.NecrolordFurnitureSet;
import net.minecraft.data.metadata.PackMetadataGenerator;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@Mod(value = NecrolordFurnitureSet.ID, dist = Dist.CLIENT)
public final class NecrolordFurnitureSetDataEntryPoint {
    public NecrolordFurnitureSetDataEntryPoint(IEventBus modBus) {
        modBus.addListener(GatherDataEvent.Client.class, event -> {
            event.createProvider(output -> PackMetadataGenerator.forFeaturePack(output, Component.literal("Necrolord Furniture Set resources")));
        });
    }
}
