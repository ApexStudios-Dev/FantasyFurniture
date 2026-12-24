package dev.apexstudios.fantasyfurniture.decorations;

import dev.apexstudios.fantasyfurniture.FantasyFurniture;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(DecorationsFurnitureModule.ID)
public class DecorationsFurnitureModule {
    public static final String ID = FantasyFurniture.ID + "_decorations";

    public DecorationsFurnitureModule(IEventBus modBus) {
    }
}