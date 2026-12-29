package dev.apexstudios.fantasyfurniture.client.model;

import com.mojang.math.Quadrant;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.renderer.block.dispatch.Variant;
import net.minecraft.client.renderer.block.dispatch.VariantMutator;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.client.model.generators.blockstate.CustomBlockStateModelBuilder;
import net.neoforged.neoforge.client.model.generators.blockstate.UnbakedMutator;

public final class FurnitureBlockStateModelBuilder extends CustomBlockStateModelBuilder {
    private final Variant.SimpleModelState modelState;

    public FurnitureBlockStateModelBuilder() {
        this(new Variant.SimpleModelState(Quadrant.R0, Quadrant.R0, Quadrant.R0, false));
    }

    private FurnitureBlockStateModelBuilder(Variant.SimpleModelState modelState) {
        this.modelState = modelState;
    }

    @Override
    public FurnitureBlockStateModelBuilder with(VariantMutator variantMutator) {
        var mutated = variantMutator.apply(new Variant(ModelLocationUtils.getModelLocation(Blocks.AIR), modelState));
        return new FurnitureBlockStateModelBuilder(mutated.modelState());
    }

    @Override
    public CustomBlockStateModelBuilder with(UnbakedMutator variantMutator) {
        return new Simple(variantMutator.apply(toUnbaked()));
    }

    @Override
    public FurnitureBlockStateModel.Unbaked toUnbaked() {
        return new FurnitureBlockStateModel.Unbaked(modelState);
    }
}
