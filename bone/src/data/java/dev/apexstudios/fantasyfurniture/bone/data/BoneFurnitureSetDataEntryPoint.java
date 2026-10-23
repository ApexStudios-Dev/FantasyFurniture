package dev.apexstudios.fantasyfurniture.bone.data;

import dev.apexstudios.fantasyfurniture.bone.BoneFurnitureSet;
import net.minecraft.data.metadata.PackMetadataGenerator;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@Mod(value = BoneFurnitureSet.ID, dist = Dist.CLIENT)
public final class BoneFurnitureSetDataEntryPoint {
    public BoneFurnitureSetDataEntryPoint(IEventBus modBus) {
        modBus.addListener(GatherDataEvent.Client.class, event -> {
            event.createProvider(output -> PackMetadataGenerator.forFeaturePack(output, Component.literal("Bone Furniture Set resources")));
        });
    }
}
