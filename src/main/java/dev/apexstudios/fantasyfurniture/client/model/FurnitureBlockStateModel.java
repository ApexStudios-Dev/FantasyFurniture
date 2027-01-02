package dev.apexstudios.fantasyfurniture.client.model;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.apexstudios.fantasyfurniture.FurnitureRegistry;
import dev.apexstudios.fantasyfurniture.block.FurnitureBase;
import dev.apexstudios.fantasyfurniture.block.FurnitureBlockEntity;
import java.util.List;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.renderer.block.dispatch.Variant;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.block.CustomUnbakedBlockStateModel;
import org.jspecify.annotations.Nullable;

public class FurnitureBlockStateModel implements BlockStateModel {
    private final ModelBaker baker;
    private final ModelState modelState;
    private final BlockStateModelPart fallback;

    public FurnitureBlockStateModel(ModelBaker baker, ModelState modelState) {
        this.baker = baker;
        this.modelState = modelState;

        fallback = baker.missingBlockModelPart();
    }

    private @Nullable GeometryKey resolveKey(BlockAndTintGetter level, BlockPos pos, BlockState blockState) {
        var modelData = level.getModelData(pos);
        var localOffset = modelData.get(FurnitureBlockEntity.LOCAL_OFFSET);
        var facing = modelData.get(FurnitureBlockEntity.FACING);

        if(localOffset == null) {
            localOffset = BlockPos.ZERO;
        }

        if(facing == null) {
            facing = Direction.NORTH;
        }

        var targetBlockState = blockState;
        var targetPos = pos;

        if(blockState.is(FurnitureRegistry.PART_BLOCK)) {
            if(level.getBlockEntity(pos) instanceof FurnitureBlockEntity blockEntity) {
                targetPos = blockEntity.getMasterPos();
                targetBlockState = level.getBlockState(targetPos);
            } else {
                for(var dir : Direction.values()) {
                    var neighborPos = pos.relative(dir);
                    var neighborBlockState = level.getBlockState(neighborPos);

                    if(FurnitureBase.resolveModelId(level, neighborPos, neighborBlockState) != null) {
                        targetPos = neighborPos;
                        targetBlockState = neighborBlockState;
                        break;
                    }

                    if(level.getBlockEntity(neighborPos) instanceof FurnitureBlockEntity blockEntity) {
                        targetPos = blockEntity.getMasterPos();
                        targetBlockState = level.getBlockState(targetPos);
                        break;
                    }
                }
            }
        }

        var modelId = FurnitureBase.resolveModelId(level, targetPos, targetBlockState);

        if(modelId == null) {
            return null;
        }

        var activeModelState = FurnitureModelSlicer.getPartModelState(facing);
        return new GeometryKey(modelId, localOffset.asLong(), activeModelState);
    }

    private BlockStateModelPart getOrBakePart(@Nullable GeometryKey key) {
        if(key == null) {
            return fallback;
        }

        return FurnitureModelSlicer.getOrBakePart(baker, key);
    }

    @Override
    public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState blockState, RandomSource random, List<BlockStateModelPart> output) {
        var key = resolveKey(level, pos, blockState);

        if(key == null) {
            return;
        }

        output.add(getOrBakePart(key));
    }

    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
        output.add(fallback);
    }

    @Override
    public @Nullable Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState blockState, RandomSource random) {
        var key = resolveKey(level, pos, blockState);
        return key == null ? this : key;
    }

    @Override
    public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState blockState) {
        return getOrBakePart(resolveKey(level, pos, blockState)).particleMaterial();
    }

    @Override
    public Material.Baked particleMaterial() {
        return fallback.particleMaterial();
    }

    @Override
    public @BakedQuad.MaterialFlags int materialFlags() {
        return fallback.materialFlags();
    }

    public record GeometryKey(Identifier modelId, long packedOffset, ModelState modelState) {}

    public record Unbaked(Variant.SimpleModelState modelState) implements CustomUnbakedBlockStateModel {
        public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Variant.SimpleModelState.MAP_CODEC.forGetter(Unbaked::modelState)
        ).apply(i, Unbaked::new));

        @Override
        public MapCodec<Unbaked> codec() {
            return MAP_CODEC;
        }

        @Override
        public BlockStateModel bake(ModelBaker baker) {
            var modelState = modelState().asModelState();
            FurnitureModelSlicer.preBakeAll(baker, modelState);
            return new FurnitureBlockStateModel(baker, modelState);
        }

        @Override
        public void resolveDependencies(Resolver resolver) {
        }
    }
}
