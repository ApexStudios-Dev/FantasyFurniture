package dev.apexstudios.fantasyfurniture.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.sounds.BlockSoundSet;

public record FurnitureDefinition(
        Identifier model,
        Optional<ResourceKey<BlockSoundSet>> soundSet
) {
    public static final Codec<FurnitureDefinition> CODEC = RecordCodecBuilder.create(i -> i.group(
            Identifier.CODEC.fieldOf("model").forGetter(FurnitureDefinition::model),
            ResourceKey.codec(Registries.BLOCK_SOUND_SET).optionalFieldOf("sound_set").forGetter(FurnitureDefinition::soundSet)
    ).apply(i, FurnitureDefinition::new));

    public static final Codec<FurnitureDefinition> NETWORK_CODEC = CODEC;

    public static final StreamCodec<ByteBuf, FurnitureDefinition> STREAM_CODEC = StreamCodec.composite(
            Identifier.STREAM_CODEC, FurnitureDefinition::model,
            ResourceKey.streamCodec(Registries.BLOCK_SOUND_SET).apply(ByteBufCodecs::optional), FurnitureDefinition::soundSet,
            FurnitureDefinition::new
    );
}
