package dev.apexstudios.fantasyfurniture.dunmer.data;

import dev.apexstudios.fantasyfurniture.data.FurnitureDatagenTemplates;
import dev.apexstudios.fantasyfurniture.data.FurnitureDefinition;
import dev.apexstudios.fantasyfurniture.data.PlacementRotation;
import dev.apexstudios.fantasyfurniture.dunmer.DunmerFurnitureSet;
import dev.apexstudios.fantasyfurniture.set.FurnitureKeys;
import net.minecraft.core.particles.ParticleTypes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

@Mod(value = DunmerFurnitureSet.ID, dist = Dist.CLIENT)
public final class DunmerDataEntryPoint {
    static {
        FurnitureDatagenTemplates.WOODEN
                .derive()
                .overridePlacementRotation(FurnitureKeys.FLOOR_LIGHT, PlacementRotation.NONE)
                .addParticle(
                        FurnitureKeys.FLOOR_LIGHT,
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 7.75, 29, 7.75),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 7.75, 29, 7.75)
                )
                .addParticle(
                        FurnitureKeys.CHANDELIER,
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 3.125, 11, 3.125),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 3.125, 11, 12.375),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 12.375, 11, 12.375),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 12.375, 11, 3.125),

                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 3.125, 11, 3.125),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 3.125, 11, 12.375),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 12.375, 11, 12.375),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 12.375, 11, 3.125)
                )
                .build()
                .bake(DunmerFurnitureSet.REGISTREE, DunmerFurnitureSet.FURNITURE_SET);
    }
}
