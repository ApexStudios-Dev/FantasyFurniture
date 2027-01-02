package dev.apexstudios.fantasyfurniture.necrolord.data;

import dev.apexstudios.fantasyfurniture.data.FurnitureDatagenTemplates;
import dev.apexstudios.fantasyfurniture.data.FurnitureDefinition;
import dev.apexstudios.fantasyfurniture.data.PlacementRotation;
import dev.apexstudios.fantasyfurniture.necrolord.NecrolordFurnitureSet;
import dev.apexstudios.fantasyfurniture.set.FurnitureKeys;
import net.minecraft.core.particles.ParticleTypes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

@Mod(value = NecrolordFurnitureSet.ID, dist = Dist.CLIENT)
public final class NecrolordDataEntryPoint {
    static {
        FurnitureDatagenTemplates.STONE
                .derive()
                .overridePlacementRotation(FurnitureKeys.FLOOR_LIGHT, PlacementRotation.HORIZONTAL_AXIS)
                .addParticle(
                        FurnitureKeys.FLOOR_LIGHT,
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 2.5, 29, 7.75),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 13, 29, 7.75),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 7.75, 30, 7.75),

                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 2.5, 29, 7.75),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 13, 29, 7.75),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 7.75, 30, 7.75)
                )
                .addParticle(
                        FurnitureKeys.WALL_LIGHT,
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 7.75, 14.5, 9.25),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 7.75, 14.5, 9.25)
                )
                .addParticle(
                        FurnitureKeys.CHANDELIER,
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 7.75, 8.5, 7.75),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 7.75, 8.5, 7.75)
                )
                .build()
                .bake(NecrolordFurnitureSet.REGISTREE, NecrolordFurnitureSet.FURNITURE_SET);
    }
}
