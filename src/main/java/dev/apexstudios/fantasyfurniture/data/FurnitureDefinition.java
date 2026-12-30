package dev.apexstudios.fantasyfurniture.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

public record FurnitureDefinition(
        Identifier model,
        PlacementRotation placementRotation,
        List<ParticleEmitter> particles,
        List<BlockPos> litCells
) {
    public static final Codec<FurnitureDefinition> CODEC = RecordCodecBuilder.create(i -> i.group(
            Identifier.CODEC.fieldOf("model").forGetter(FurnitureDefinition::model),
            PlacementRotation.CODEC.optionalFieldOf("placement_rotation", PlacementRotation.NONE).forGetter(FurnitureDefinition::placementRotation),
            ParticleEmitter.CODEC.listOf().optionalFieldOf("particles", List.of()).forGetter(FurnitureDefinition::particles),
            BlockPos.CODEC.listOf().optionalFieldOf("lit_cells", List.of()).forGetter(FurnitureDefinition::litCells)
    ).apply(i, FurnitureDefinition::new));

    public static final Codec<FurnitureDefinition> NETWORK_CODEC = CODEC;

    public boolean isLitCell(BlockPos localOffset) {
        return litCells.isEmpty() || litCells.contains(localOffset);
    }

    public record ParticleEmitter(
            ParticleOptions particle,
            Vec3 position,
            Vec3 velocity,
            float chance
    ) {
        public ParticleEmitter(ParticleOptions particle, double x, double y, double z) {
            this(particle, new Vec3(x, y, z), Vec3.ZERO, 1F);
        }

        public static final Codec<ParticleEmitter> CODEC = RecordCodecBuilder.create(i -> i.group(
                ParticleTypes.CODEC.fieldOf("particle").forGetter(ParticleEmitter::particle),
                Vec3.CODEC.fieldOf("position").forGetter(ParticleEmitter::position),
                Vec3.CODEC.optionalFieldOf("velocity", Vec3.ZERO).forGetter(ParticleEmitter::velocity),
                Codec.FLOAT.optionalFieldOf("chance", 1F).forGetter(ParticleEmitter::chance)
        ).apply(i, ParticleEmitter::new));
    }
}
