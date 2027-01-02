package dev.apexstudios.fantasyfurniture.royal.data;

import dev.apexstudios.fantasyfurniture.data.FurnitureDatagenTemplates;
import dev.apexstudios.fantasyfurniture.data.FurnitureDefinition;
import dev.apexstudios.fantasyfurniture.data.PlacementRotation;
import dev.apexstudios.fantasyfurniture.royal.RoyalFurnitureSet;
import dev.apexstudios.fantasyfurniture.set.FurnitureKeys;
import net.minecraft.core.particles.ParticleTypes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

@Mod(value = RoyalFurnitureSet.ID, dist = Dist.CLIENT)
public final class RoyalDataEntryPoint {
    static {
        FurnitureDatagenTemplates.STONE
                .derive()
                .overridePlacementRotation(FurnitureKeys.FLOOR_LIGHT, PlacementRotation.HORIZONTAL_AXIS)
                .addParticle(
                        FurnitureKeys.FLOOR_LIGHT,
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 3.75, 30, 7.75),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 11.75, 30, 7.75),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 7.75, 31, 7.75),

                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 3.75, 30, 7.75),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 11.75, 30, 7.75),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 7.75, 31, 7.75)
                )
                .addParticle(
                        FurnitureKeys.WALL_LIGHT,
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 5.8, 10, 12.95),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 9.8, 10, 12.95),

                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 5.8, 10, 12.95),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 9.8, 10, 12.95)
                )
                .addParticle(
                        FurnitureKeys.CHANDELIER,
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 2.9, 10.5, 2.95),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 2.9, 10.5, 12.45),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 12.65, 10.5, 12.45),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 12.65, 10.5, 2.95),

                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 2.9, 10.5, 2.95),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 2.9, 10.5, 12.45),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 12.65, 10.5, 12.45),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 12.65, 10.5, 2.95)
                )
                .build()
                .bake(RoyalFurnitureSet.REGISTREE, RoyalFurnitureSet.FURNITURE_SET);
    }
}
