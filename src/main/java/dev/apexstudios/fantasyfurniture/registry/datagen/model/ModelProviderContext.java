package dev.apexstudios.fantasyfurniture.registry.datagen.model;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;

public record ModelProviderContext(
        BlockModelGenerators blockModels,
        ItemModelGenerators itemModels
) { }
