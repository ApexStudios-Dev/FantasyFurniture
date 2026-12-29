package dev.apexstudios.fantasyfurniture.nordic.data;

import dev.apexstudios.fantasyfurniture.nordic.NordicFurnitureSet;
import net.minecraft.data.metadata.PackMetadataGenerator;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@Mod(value = NordicFurnitureSet.ID, dist = Dist.CLIENT)
public final class NordicFurnitureSetDataEntryPoint {
    public NordicFurnitureSetDataEntryPoint() {
        NordicFurnitureSet.REGISTREE.events().addListener(GatherDataEvent.Client.class, event -> {
            event.addProvider(output -> PackMetadataGenerator.forFeaturePack(output, Component.literal("Nordic Furniture Set resources")));

            event.addProvider(NordicDataMapProvider::new);
            event.addProvider(NordicModelProvider::new);
        });
    }
}
