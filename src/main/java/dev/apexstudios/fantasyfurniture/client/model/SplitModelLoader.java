package dev.apexstudios.fantasyfurniture.client.model;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.math.Quadrant;
import dev.apexstudios.fantasyfurniture.FantasyFurniture;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.client.resources.model.cuboid.CuboidFace;
import net.minecraft.client.resources.model.cuboid.CuboidModel;
import net.minecraft.client.resources.model.cuboid.CuboidModelElement;
import net.minecraft.client.resources.model.cuboid.CuboidRotation;
import net.minecraft.client.resources.model.cuboid.UnbakedCuboidGeometry;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.model.EmptyModel;
import net.neoforged.neoforge.client.model.UnbakedModelLoader;
import org.apache.commons.lang3.mutable.MutableObject;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector3i;
import org.joml.Vector3ic;
import org.jspecify.annotations.Nullable;

public final class SplitModelLoader implements UnbakedModelLoader<UnbakedModel> {
    public static final String ID = "split_model";
    public static final Identifier REGISTRY_NAME = FantasyFurniture.REGISTREE.identifier(ID);
    public static final SplitModelLoader INSTANCE = new SplitModelLoader();
    public static final ThreadLocal<Boolean> BY_PASS_BOUNDS = ThreadLocal.withInitial(() -> false);
    public static final float EPSILON = 1.0E-4F;

    @Override
    public UnbakedModel read(JsonObject wrapperJson, JsonDeserializationContext context) throws JsonParseException {
        var master = parseMaster(wrapperJson, context);
        var offset = new Vector3i();

        if(wrapperJson.has("offset")) {
            var offsetArray = GsonHelper.getAsJsonArray(wrapperJson, "offset");

            offset.set(
                    GsonHelper.convertToInt(offsetArray.get(0), "offset[0]"),
                    GsonHelper.convertToInt(offsetArray.get(1), "offset[1]"),
                    GsonHelper.convertToInt(offsetArray.get(2), "offset[2]")
            );
        }

        var mirror = GsonHelper.getAsBoolean(wrapperJson, "mirror", false);

        return splitModel(master, offset, mirror);
    }

    private CuboidModel parseMaster(JsonObject wrapperJson, JsonDeserializationContext context) throws JsonParseException {
        var modelId = Identifier.parse(GsonHelper.getAsString(wrapperJson, "model"));
        var fileLoc = modelId.withPath(path -> "split_models/" + path + ".json");
        var resource = Minecraft.getInstance().getResourceManager().getResource(fileLoc).orElseThrow(() -> new JsonParseException(
                "Missing master split model: " + fileLoc
        ));

        JsonObject masterJson;

        try(var reader = resource.openAsReader()) {
            masterJson = GsonHelper.parse(reader);
        } catch(IOException e) {
            throw new JsonParseException("Failed to read master split model: " + fileLoc, e);
        }

        UnbakedModel masterUnbaked;
        BY_PASS_BOUNDS.set(true);

        try {
            masterUnbaked = context.deserialize(masterJson, UnbakedModel.class);
        } finally {
            BY_PASS_BOUNDS.remove();
        }

        if(!(masterUnbaked instanceof CuboidModel master)) {
            throw new JsonParseException("Expected CuboidModel for split master model: " + modelId);
        }

        return master;
    }

    private CuboidModelElement transformElement(CuboidModelElement element, boolean mirror) {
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

    private CuboidFace mirrorFaceZ(Direction dir, CuboidFace face) {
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

    private UnbakedModel splitModel(CuboidModel master, Vector3ic offset, boolean mirror) throws JsonParseException {
        if(!(master.geometry() instanceof UnbakedCuboidGeometry(var elements))) {
            return EmptyModel.INSTANCE;
        }

        var sectionElements = new ArrayList<CuboidModelElement>();
        var cellMin = new Vector3f(offset).mul(16F);
        var cellMax = new Vector3f(cellMin).add(16F, 16F, 16F);

        for(var element : elements) {
            var sliced = sliceElement(element, offset, cellMin, cellMax, mirror);

            if(sliced != null) {
                sectionElements.add(sliced);
            }
        }

        return new CuboidModel(
                new UnbakedCuboidGeometry(sectionElements),
                master.guiLight(),
                master.ambientOcclusion(),
                master.transforms(),
                master.textureSlots(),
                master.parent(),
                master.rootTransform(),
                master.partVisibility(),
                master.itemLayerFaceData()
        );
    }

    private @Nullable CuboidModelElement sliceElement(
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

            var shiftedFrom = from.sub(cellMin, new Vector3f());
            var shiftedTo = to.sub(cellMin, new Vector3f());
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
                clampedFrom.sub(cellMin),
                clampedTo.sub(cellMin),
                Collections.unmodifiableMap(slicedFaces),
                null,
                element.shadeDirectionOverride(),
                element.lightEmission(),
                element.faceData()
        );
    }

    private Vector3fc safeDiv(Vector3fc num, Vector3fc den) {
        return new Vector3f(
                Math.abs(den.x()) < EPSILON ? 0F : num.x() / den.x(),
                Math.abs(den.y()) < EPSILON ? 0F : num.y() / den.y(),
                Math.abs(den.z()) < EPSILON ? 0F : num.z() / den.z()
        );
    }

    private CuboidFace.@Nullable UVs sliceFaceUVs(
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

    private Vector3ic box(Vector3fc from, Vector3fc to) {
        return new Vector3i(
                box(from.x(), to.x()),
                box(from.y(), to.y()),
                box(from.z(), to.z())
        );
    }

    private int box(float from, float to) {
        return (int) Math.floor(((from + to) * .5F) / 16F);
    }

    private boolean overlapsAxis(float from, float to, float cellMin, float cellMax) {
        if(Math.abs(to - from) < EPSILON) {
            return from >= cellMin - EPSILON && from < cellMax - EPSILON;
        }

        return to >= cellMin - EPSILON && from < cellMax - EPSILON;
    }
}
