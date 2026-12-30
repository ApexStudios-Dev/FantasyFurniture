package dev.apexstudios.fantasyfurniture.client;

import dev.apexstudios.fantasyfurniture.FantasyFurniture;
import dev.apexstudios.fantasyfurniture.client.model.FurnitureItemModel;
import dev.apexstudios.fantasyfurniture.client.model.FurnitureModelSlicer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = FantasyFurniture.ID, dist = Dist.CLIENT)
public final class FantasyFurnitureClientEntryPoint {
    static {
        FurnitureModelSlicer.register();
        FurnitureItemModel.register();
    }

    public FantasyFurnitureClientEntryPoint() {
        NeoForge.EVENT_BUS.addListener(FurnitureBlockOutlineExtractor::extract);
        NeoForge.EVENT_BUS.addListener(FurnitureBlockBreakingExtractor::extract);
    }
}
