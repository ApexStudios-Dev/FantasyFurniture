package dev.apexstudios.fantasyfurniture.nordic.data;

import dev.apexstudios.fantasyfurniture.data.FurnitureDatagenTemplates;
import dev.apexstudios.fantasyfurniture.data.FurnitureDefinition;
import dev.apexstudios.fantasyfurniture.data.PlacementRotation;
import dev.apexstudios.fantasyfurniture.nordic.NordicFurnitureSet;
import dev.apexstudios.fantasyfurniture.set.FurnitureKeys;
import net.minecraft.core.particles.ParticleTypes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

@Mod(value = NordicFurnitureSet.ID, dist = Dist.CLIENT)
public final class NordicDataEntryPoint {
    static {
        FurnitureDatagenTemplates.WOODEN
                .derive()
                .overridePlacementRotation(FurnitureKeys.FLOOR_LIGHT, PlacementRotation.NONE)
                .addParticle(
                        FurnitureKeys.FLOOR_LIGHT,
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 7.75, 27.75, 3.75),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 11.75, 27.75, 7.75),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 3.75, 27.75, 7.75),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 7.75, 27.75, 11.75),

                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 7.75, 27.75, 3.75),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 11.75, 27.75, 7.75),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 3.75, 27.75, 7.75),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 7.75, 27.75, 11.75)
                )
                .addParticle(
                        FurnitureKeys.WALL_LIGHT,
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 7.5, 14, 9.5),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 7.5, 14, 9.5)
                )
                .addParticle(
                        FurnitureKeys.CHANDELIER,
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 12, 8, 12),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 3.5, 8, 12),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 12, 8, 3.5),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 3.5, 8, 3.5),

                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 12, 8, 12),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 3.5, 8, 12),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 12, 8, 3.5),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 3.5, 8, 3.5)
                )
                .build()
                .bake(NordicFurnitureSet.REGISTREE, NordicFurnitureSet.FURNITURE_SET);
    }
}
