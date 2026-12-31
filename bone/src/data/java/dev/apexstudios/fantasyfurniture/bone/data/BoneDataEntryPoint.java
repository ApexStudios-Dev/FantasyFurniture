package dev.apexstudios.fantasyfurniture.bone.data;

import dev.apexstudios.fantasyfurniture.bone.BoneFurnitureSet;
import dev.apexstudios.fantasyfurniture.data.FurnitureDatagenTemplates;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

@Mod(value = BoneFurnitureSet.ID, dist = Dist.CLIENT)
public final class BoneDataEntryPoint {
    static {
        FurnitureDatagenTemplates.BONE.bakeVariants(BoneFurnitureSet.REGISTREE, BoneFurnitureSet.VARIANTS);
    }
}
