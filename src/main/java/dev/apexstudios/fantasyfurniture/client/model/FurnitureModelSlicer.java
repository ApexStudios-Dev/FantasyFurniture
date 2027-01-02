package dev.apexstudios.fantasyfurniture.client.model;

import com.mojang.math.OctahedralGroup;
import com.mojang.math.Quadrant;
import dev.apexstudios.fantasyfurniture.FantasyFurniture;
import dev.apexstudios.fantasyfurniture.block.FurnitureBase;
import dev.apexstudios.fantasyfurniture.data.FurnitureModelData;
import dev.apexstudios.fantasyfurniture.data.FurnitureShapeDeriver;
import dev.apexstudios.fantasyfurniture.util.FurnitureModelHelper;
import dev.apexstudios.registree.api.util.Registrations;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.cuboid.CuboidFace;
import net.minecraft.client.resources.model.cuboid.CuboidModel;
import net.minecraft.client.resources.model.cuboid.CuboidModelElement;
import net.minecraft.client.resources.model.cuboid.CuboidRotation;
import net.minecraft.client.resources.model.cuboid.UnbakedCuboidGeometry;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextMap;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.UnbakedModelParser;
import net.neoforged.neoforge.client.registries.NeoForgeClientRegistries;
import org.apache.commons.lang3.mutable.MutableObject;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector3i;
import org.joml.Vector3ic;
import org.jspecify.annotations.Nullable;

public final class FurnitureModelSlicer {
    public static final Identifier ID = FantasyFurniture.REGISTREE.identifier("furniture");
    private static final Map<Identifier, ResolvedMaster> RESOLVED_MASTERS = new ConcurrentHashMap<>();
    private static final Map<FurnitureBlockStateModel.GeometryKey, BlockStateModelPart> PART_CACHE = new ConcurrentHashMap<>();
    private static final float EPSILON = 1.0E-4F;

    public static void register() {
        Registrations.register(
                FantasyFurniture.REGISTREE,
                NeoForgeClientRegistries.Keys.BLOCK_STATE_MODEL_TYPE,
                ID.getPath(),
                _ -> FurnitureBlockStateModel.Unbaked.MAP_CODEC
        );

        FantasyFurniture.REGISTREE.events().addListener(ModelEvent.BakingCompleted.class, _ -> {
            RESOLVED_MASTERS.clear();
            PART_CACHE.clear();
        });
    }

    public static void preBakeAll(ModelBaker baker, ModelState modelState) {
        for(var block : BuiltInRegistries.BLOCK) {
            if(!(block instanceof FurnitureBase base)) {
                continue;
            }

            var modelId = base.getFurnitureModelId(block.defaultBlockState());

            if(modelId == null) {
                continue;
            }

            for(var cell : FurnitureModelData.getCells(modelId)) {
                var key = new FurnitureBlockStateModel.GeometryKey(modelId, cell.asLong(), modelState);
                PART_CACHE.computeIfAbsent(key, k -> bakePart(baker, k));
            }
        }
    }

    public static BlockStateModelPart getOrBakePart(ModelBaker baker, FurnitureBlockStateModel.GeometryKey key) {
        var cache = PART_CACHE.get(key);

        if(cache != null) {
            return cache;
        }

        synchronized(PART_CACHE) {
            return PART_CACHE.computeIfAbsent(key, k -> bakePart(baker, k));
        }
    }

    private static BlockStateModelPart bakePart(ModelBaker baker, FurnitureBlockStateModel.GeometryKey key) {
        return bakeSection(baker, key.modelId(), BlockPos.of(key.packedOffset()), key.modelState());
    }

    public static ModelState getPartModelState(Direction masterFacing) {
        return switch(masterFacing) {
            case EAST -> BlockModelRotation.get(OctahedralGroup.ROT_90_Y_NEG);
            case SOUTH -> BlockModelRotation.get(OctahedralGroup.ROT_180_FACE_XZ);
            case WEST -> BlockModelRotation.get(OctahedralGroup.ROT_90_Y_POS);
            default -> BlockModelRotation.IDENTITY;
        };
    }

    public static @Nullable ResolvedMaster resolveMasterModel(Identifier modelId, ModelDebugName debugName) {
        var cached = RESOLVED_MASTERS.get(modelId);

        if(cached != null) {
            return cached;
        }

        var resolver = new TextureSlots.Resolver();
        CuboidModel geometryModel = null;
        var currentId = modelId;

        for(var depth = 0; depth < 8; depth++) {
            var parsed = FurnitureModelHelper.parseModel(currentId, reader ->
                    UnbakedModelParser.parse(reader) instanceof CuboidModel model ? model : null
            );

            if(parsed == null) {
                break;
            }

            resolver.addLast(parsed.textureSlots());

            if(geometryModel == null && parsed.geometry() != null) {
                geometryModel = parsed;
            }

            currentId = parsed.parent();

            if(currentId == null) {
                break;
            }
        }

        if(geometryModel == null) {
            return null;
        }

        var resolved = new ResolvedMaster(geometryModel, resolver.resolve(debugName));
        RESOLVED_MASTERS.put(modelId, resolved);
        return resolved;
    }

    public static BlockStateModelPart bakeSection(ModelBaker baker, Identifier modelId, BlockPos offset, ModelState modelState) {
        ModelDebugName debugName = modelId::toDebugFileName;
        var resolved = resolveMasterModel(modelId, debugName);

        if(resolved == null || !(resolved.model.geometry() instanceof UnbakedCuboidGeometry(var elements))) {
            return baker.missingBlockModelPart();
        }

        var master = resolved.model;
        var textureSlots = resolved.textureSlots;
        var cellOffset = new Vector3i(offset.getX(), offset.getY(), offset.getZ());
        var cells = FurnitureModelData.getCells(modelId);

        var cellMin = new Vector3f(
                cells.contains(offset.west()) ? cellOffset.x() * 16F : cellOffset.x() * 16F - (float) FurnitureShapeDeriver.CELL_TOLERANCE,
                cells.contains(offset.below()) ? cellOffset.y() * 16F : cellOffset.y() * 16F - (float) FurnitureShapeDeriver.CELL_TOLERANCE,
                cells.contains(offset.north()) ? cellOffset.z() * 16F : cellOffset.z() * 16F - (float) FurnitureShapeDeriver.CELL_TOLERANCE
        );

        var cellMax = new Vector3f(
                cells.contains(offset.east()) ? (cellOffset.x() + 1) * 16F : (cellOffset.x() + 1) * 16F + (float) FurnitureShapeDeriver.CELL_TOLERANCE,
                cells.contains(offset.above()) ? (cellOffset.y() + 1) * 16F : (cellOffset.y() + 1) * 16F + (float) FurnitureShapeDeriver.CELL_TOLERANCE,
                cells.contains(offset.south()) ? (cellOffset.z() + 1) * 16F : (cellOffset.z() + 1) * 16F + (float) FurnitureShapeDeriver.CELL_TOLERANCE
        );

        var slicedElements = new ArrayList<CuboidModelElement>();

        for(var element : elements) {
            var sliced = sliceElement(element, cellOffset, cellMin, cellMax, false);

            if(sliced != null) {
                slicedElements.add(sliced);
            }
        }

        var particle = baker.materials().resolveSlot(textureSlots, TextureSlot.PARTICLE.getId(), debugName);
        var ambientOcclusion = master.ambientOcclusion() == null || master.ambientOcclusion();

        var slicedGeometry = new UnbakedCuboidGeometry(slicedElements);
        var quads = slicedGeometry.bake(textureSlots, baker, modelState, debugName, ContextMap.EMPTY);

        return new SimpleModelWrapper(quads, ambientOcclusion, particle);
    }

    private static @Nullable CuboidModelElement sliceElement(
            CuboidModelElement element,
            Vector3ic offset,
            Vector3fc cellMin,
            Vector3fc cellMax,
            boolean mirror
    ) {
        element = transformElement(element, mirror);
        var from = element.from();
        var to = element.to();
        var originalRotation = element.rotation();
        var cellOrigin = new Vector3f(offset).mul(16F);

        if(originalRotation != null) {
            var center = from.add(to, new Vector3f()).mul(.5F);
            var pivotPx = originalRotation.origin().mul(16F, new Vector3f());
            center.sub(pivotPx);
            originalRotation.transform().transformDirection(center);
            center.add(pivotPx);

            var rotBox = new Vector3i(
                    (int) Math.floor(center.x() / 16F),
                    (int) Math.floor(center.y() / 16F),
                    (int) Math.floor(center.z() / 16F)
            );

            if(!rotBox.equals(offset)) {
                return null;
            }

            var shiftedFrom = from.sub(cellOrigin, new Vector3f());
            var shiftedTo = to.sub(cellOrigin, new Vector3f());
            var shiftedOrigin = originalRotation.origin().sub(new Vector3f(offset), new Vector3f());
            var shiftedRotation = new CuboidRotation(shiftedOrigin, originalRotation.value(), originalRotation.rescale(), originalRotation.transform());

            return new CuboidModelElement(
                    shiftedFrom,
                    shiftedTo,
                    element.faces(),
                    shiftedRotation,
                    element.shadeDirectionOverride(),
                    element.lightEmission(),
                    element.faceData()
            );
        }

        if(!overlapsAxis(from.x(), to.x(), cellMin.x(), cellMax.x()) ||
                !overlapsAxis(from.y(), to.y(), cellMin.y(), cellMax.y()) ||
                !overlapsAxis(from.z(), to.z(), cellMin.z(), cellMax.z())) {
            return null;
        }

        var clampedFrom = from.max(cellMin, new Vector3f());
        var clampedTo = to.min(cellMax, new Vector3f());
        var span = to.sub(from, new Vector3f());
        var tMin = safeDiv(clampedFrom.sub(from, new Vector3f()), span);
        var tMax = safeDiv(clampedTo.sub(from, new Vector3f()), span);
        var slicedFaces = new EnumMap<Direction, CuboidFace>(Direction.class);

        for(var entry : element.faces().entrySet()) {
            var dir = entry.getKey();

            var isCut = switch(dir) {
                case DOWN -> clampedFrom.y() > from.y() + EPSILON;
                case UP -> clampedTo.y() < to.y() - EPSILON;
                case NORTH -> clampedFrom.z() > from.z() + EPSILON;
                case SOUTH -> clampedTo.z() < to.z() - EPSILON;
                case WEST -> clampedFrom.x() > from.x() + EPSILON;
                case EAST -> clampedTo.x() < to.x() - EPSILON;
            };

            if(isCut) {
                continue;
            }

            var face = entry.getValue();
            var slicedUVs = sliceFaceUVs(dir, face.uvs(), face.rotation(), tMin, tMax);

            slicedFaces.put(dir, new CuboidFace(
                    face.cullForDirection(),
                    face.tintIndex(),
                    face.texture(),
                    slicedUVs,
                    face.rotation(),
                    face.faceData(),
                    new MutableObject<>()
            ));
        }

        return new CuboidModelElement(
                clampedFrom.sub(cellOrigin),
                clampedTo.sub(cellOrigin),
                Collections.unmodifiableMap(slicedFaces),
                null,
                element.shadeDirectionOverride(),
                element.lightEmission(),
                element.faceData()
        );
    }

    private static CuboidModelElement transformElement(CuboidModelElement element, boolean mirror) {
        if(!mirror) {
            return element;
        }

        var from = new Vector3f(element.from());
        var to = new Vector3f(element.to());

        var oldFromZ = from.z();
        var oldToZ = to.z();
        from.z = 16F - oldToZ;
        to.z = 16F - oldFromZ;

        var mirroredFaces = new EnumMap<Direction, CuboidFace>(Direction.class);

        for(var entry : element.faces().entrySet()) {
            var dir = entry.getKey();
            var face = entry.getValue();
            var newDir = dir.getAxis() == Direction.Axis.Z ? dir.getOpposite() : dir;
            mirroredFaces.put(newDir, mirrorFaceZ(dir, face));
        }

        return new CuboidModelElement(
                from,
                to,
                mirroredFaces,
                element.rotation(),
                element.shadeDirectionOverride(),
                element.lightEmission(),
                element.faceData()
        );
    }

    private static boolean overlapsAxis(float from, float to, float cellMin, float cellMax) {
        if(Math.abs(to - from) < EPSILON) {
            if(Math.abs(from - cellMax) < EPSILON && cellMax > 0F) {
                return true;
            }

            return from >= cellMin - EPSILON && from < cellMax - EPSILON;
        }

        return to >= cellMin - EPSILON && from < cellMax - EPSILON;
    }

    private static Vector3fc safeDiv(Vector3fc num, Vector3fc den) {
        return new Vector3f(
                Math.abs(den.x()) < EPSILON ? 0F : num.x() / den.x(),
                Math.abs(den.y()) < EPSILON ? 0F : num.y() / den.y(),
                Math.abs(den.z()) < EPSILON ? 0F : num.z() / den.z()
        );
    }

    private static CuboidFace.@Nullable UVs sliceFaceUVs(
            Direction dir,
            CuboidFace.@Nullable UVs uvs,
            Quadrant rotation,
            Vector3fc min,
            Vector3fc max
    ) {
        if(uvs == null) {
            return null;
        }

        var fMin = new Vector2f();
        var fMax = new Vector2f();

        switch(dir) {
            case NORTH -> {
                fMin.set(1F - max.x(), 1F - max.y());
                fMax.set(1F - min.x(), 1F - min.y());
            }
            case SOUTH -> {
                fMin.set(min.x(), 1F - max.y());
                fMax.set(max.x(), 1F - min.y());
            }
            case WEST -> {
                fMin.set(min.z(), 1F - max.y());
                fMax.set(max.z(), 1F - min.y());
            }
            case EAST -> {
                fMin.set(1F - max.z(), 1F - max.y());
                fMax.set(1F - min.z(), 1F - min.y());
            }
            case UP -> {
                fMin.set(min.x(), min.z());
                fMax.set(max.x(), max.z());
            }
            case DOWN -> {
                fMin.set(min.x(), 1F - max.z());
                fMax.set(max.x(), 1F - min.z());
            }
        }

        var uvMinFrac = new Vector2f();
        var uvMaxFrac = new Vector2f();

        switch(rotation) {
            case R0 -> {
                uvMinFrac.set(fMin.x(), fMin.y());
                uvMaxFrac.set(fMax.x(), fMax.y());
            }
            case R90 -> {
                uvMinFrac.set(1F - fMax.y(), fMin.x());
                uvMaxFrac.set(1F - fMin.y(), fMax.x());
            }
            case R180 -> {
                uvMinFrac.set(1F - fMax.x(), 1F - fMax.y());
                uvMaxFrac.set(1F - fMin.x(), 1F - fMin.y());
            }
            case R270 -> {
                uvMinFrac.set(fMin.y(), 1F - fMax.x());
                uvMaxFrac.set(fMax.y(), 1F - fMin.x());
            }
        }

        return new CuboidFace.UVs(
                Mth.lerp(uvMinFrac.x(), uvs.minU(), uvs.maxU()),
                Mth.lerp(uvMinFrac.y(), uvs.minV(), uvs.maxV()),
                Mth.lerp(uvMaxFrac.x(), uvs.minU(), uvs.maxU()),
                Mth.lerp(uvMaxFrac.y(), uvs.minV(), uvs.maxV())
        );
    }

    private static CuboidFace mirrorFaceZ(Direction dir, CuboidFace face) {
        var cull = face.cullForDirection();

        if(cull != null && cull.getAxis() == Direction.Axis.Z) {
            cull = cull.getOpposite();
        }

        var uvs = face.uvs();

        if(uvs != null) {
            if(dir.getAxis().isHorizontal()) {
                uvs = new CuboidFace.UVs(
                        uvs.maxU(), uvs.minV(),
                        uvs.minU(), uvs.maxV()
                );
            } else {
                uvs = new CuboidFace.UVs(
                        uvs.minU(), uvs.maxV(),
                        uvs.maxU(), uvs.minV()
                );
            }
        }

        return new CuboidFace(
                cull,
                face.tintIndex(),
                face.texture(),
                uvs,
                face.rotation(),
                face.faceData(),
                new MutableObject<>()
        );
    }

    public record ResolvedMaster(CuboidModel model, TextureSlots textureSlots) {}
}
