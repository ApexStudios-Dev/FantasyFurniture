package dev.apexstudios.fantasyfurniture.bone.data;

import dev.apexstudios.fantasyfurniture.bone.BoneFurnitureSet;
import dev.apexstudios.fantasyfurniture.data.FurnitureDatagenTemplates;
import dev.apexstudios.fantasyfurniture.data.FurnitureDefinition;
import dev.apexstudios.fantasyfurniture.data.PlacementRotation;
import dev.apexstudios.fantasyfurniture.set.FurnitureKeys;
import net.minecraft.core.particles.ParticleTypes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

@Mod(value = BoneFurnitureSet.ID, dist = Dist.CLIENT)
public final class BoneDataEntryPoint {
    static {
        FurnitureDatagenTemplates.BONE
                .derive()
                .overridePlacementRotation(FurnitureKeys.FLOOR_LIGHT, PlacementRotation.HORIZONTAL_AXIS)
                .addParticle(
                        FurnitureKeys.FLOOR_LIGHT,
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 3.75, 28.75, 7.75),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 11.75, 28.75, 7.75),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 7.75, 29.75, 7.75),

                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 3.75, 28.75, 7.75),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 11.75, 28.75, 7.75),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 7.75, 29.75, 7.75)
                )
                .addParticle(
                        FurnitureKeys.WALL_LIGHT,
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 7.75, 14, 9.5),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 7.75, 14, 9.5)
                )
                .addParticle(
                        FurnitureKeys.CHANDELIER,
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 1.375, 10, 7.75),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 14.125, 10, 12.75),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 7.75, 10, 1.25),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.FLAME, 7.75, 10, 14.25),

                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 1.375, 10, 7.75),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 14.125, 10, 12.75),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 7.75, 10, 1.25),
                        new FurnitureDefinition.ParticleEmitter(ParticleTypes.SMOKE, 7.75, 10, 14.25)
                )
                .build()
                .bakeVariants(BoneFurnitureSet.REGISTREE, BoneFurnitureSet.VARIANTS);
    }
}
