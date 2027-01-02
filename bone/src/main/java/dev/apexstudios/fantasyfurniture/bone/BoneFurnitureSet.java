package dev.apexstudios.fantasyfurniture.bone;

import dev.apexstudios.fantasyfurniture.FantasyFurniture;
import dev.apexstudios.fantasyfurniture.set.FurnitureTemplates;
import dev.apexstudios.fantasyfurniture.set.FurnitureVariants;
import dev.apexstudios.registree.api.Registree;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(BoneFurnitureSet.ID)
public final class BoneFurnitureSet {
    public static final String ID = FantasyFurniture.ID + "_bone";
    public static final Registree REGISTREE = Registree.create(ID);
    public static final FurnitureVariants VARIANTS = FurnitureTemplates.BONE.bakeVariants(REGISTREE, "skeleton", "wither");

    public BoneFurnitureSet(IEventBus modBus) {
        REGISTREE.register(modBus);
    }
}
