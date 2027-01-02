package dev.apexstudios.fantasyfurniture.venthyr.data;

import dev.apexstudios.fantasyfurniture.data.FurnitureDatagenTemplates;
import dev.apexstudios.fantasyfurniture.data.FurnitureDefinition;
import dev.apexstudios.fantasyfurniture.data.PlacementRotation;
import dev.apexstudios.fantasyfurniture.set.FurnitureKeys;
import dev.apexstudios.fantasyfurniture.venthyr.VenthyrFurnitureSet;
import net.minecraft.core.particles.ParticleTypes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

@Mod(value = VenthyrFurnitureSet.ID, dist = Dist.CLIENT)
public final class VenthyrDataEntryPoint {
    static {
        FurnitureDatagenTemplates.WOODEN
                .derive()
                .overridePlacementRotation(FurnitureKeys.FLOOR_LIGHT, PlacementRotation.NONE)
                .addParticle(
                        FurnitureKeys.FLOOR_LIGHT,
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 4.375, 28.75, 4.4),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 4.375, 28.75, 11.15),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 11.125, 28.75, 11.15),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 11.125, 28.75, 4.4),

                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 4.375, 28.75, 4.4),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 4.375, 28.75, 11.15),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 11.125, 28.75, 11.15),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 11.125, 28.75, 4.4)
                )
                .addParticle(
                        FurnitureKeys.WALL_LIGHT,
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 5.5, 11, 12),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 10, 11, 12),

                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 5.5, 11, 12),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 10, 11, 12)
                )
                .addParticle(
                        FurnitureKeys.CHANDELIER,
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 2.75, 7, 2.75),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 2.75, 7, 12.75),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 12.75, 7, 12.75),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 12.75, 7, 2.75),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 4.75, 10, 4.75),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 4.75, 10, 10.75),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 10.75, 10, 10.75),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 10.75, 10, 4.75),

                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 2.75, 7, 2.75),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 2.75, 7, 12.75),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 12.75, 7, 12.75),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 12.75, 7, 2.75),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 4.75, 10, 4.75),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 4.75, 10, 10.75),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 10.75, 10, 10.75),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 10.75, 10, 4.75)
                )
                .build()
                .bake(VenthyrFurnitureSet.REGISTREE, VenthyrFurnitureSet.FURNITURE_SET);
    }
}
