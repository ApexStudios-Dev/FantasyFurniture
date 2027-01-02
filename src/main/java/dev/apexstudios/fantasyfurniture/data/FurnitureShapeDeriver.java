package dev.apexstudios.fantasyfurniture.data;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.apexstudios.fantasyfurniture.util.FurnitureModelHelper;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

public final class FurnitureShapeDeriver {
    public static final double CELL_TOLERANCE = 3D;

    private static final Comparator<BlockPos> CELL_ORDER = Comparator
            .<BlockPos>comparingInt(pos -> Math.abs(pos.getX()) + Math.abs(pos.getY()) + Math.abs(pos.getZ()))
            .thenComparingInt(BlockPos::getY)
            .thenComparingInt(BlockPos::getZ)
            .thenComparingInt(BlockPos::getX);

    public static DerivedModel deriveFromResourceManager(Identifier modelId) {
        return derive(id -> FurnitureModelHelper.parseModel(id, reader -> JsonParser.parseReader(reader).getAsJsonObject()), modelId);
    }

    public static DerivedModel derive(Function<Identifier, @Nullable JsonObject> jsonLoader, Identifier modelId) {
        var elements = resolveElements(jsonLoader, modelId, 0);

        if(elements.isEmpty()) {
            var fullBox = new VoxelBox(0D, 0D, 0D, 16D, 16D, 16D);

            return new DerivedModel(
                    List.of(new DerivedCell(BlockPos.ZERO, List.of(fullBox))),
                    Shapes.block(),
                    List.of()
            );
        }

        var cellBoxes = new LinkedHashMap<BlockPos, List<VoxelBox>>();
        var unrotatedNorth = Shapes.empty();
        var rotatedBoxes = new ArrayList<VoxelBox>();

        for(var element : elements) {
            var bounds = element.rotatedBounds();

            var tolX = Math.clamp((bounds.maxX - bounds.minX) * .49D, 1.0E-5D, CELL_TOLERANCE);
            var tolY = Math.clamp((bounds.maxY - bounds.minY) * .49D, 1.0E-5D, CELL_TOLERANCE);
            var tolZ = Math.clamp((bounds.maxZ - bounds.minZ) * .49D, 1.0E-5D, CELL_TOLERANCE);

            var minX = cellIndex(bounds.minX, bounds.maxX, true);
            var minY = cellIndex(bounds.minY, bounds.maxY, true);
            var minZ = cellIndex(bounds.minZ, bounds.maxZ, true);

            var maxX = Math.max(minX, cellIndex(bounds.minX, bounds.maxX, false));
            var maxY = Math.max(minY, cellIndex(bounds.minY, bounds.maxY, false));
            var maxZ = Math.max(minZ, cellIndex(bounds.minZ, bounds.maxZ, false));

            for(var bx = minX; bx <= maxX; bx++) {
                var localMinX = Math.clamp(bounds.minX - bx * 16D, 0D, 16D);
                var localMaxX = Math.clamp(bounds.maxX - bx * 16D, 0D, 16D);

                if(localMaxX == localMinX) {
                    localMaxX = Math.min(16D, localMinX + .1D);
                }

                for(var by = minY; by <= maxY; by++) {
                    var localMinY = Math.clamp(bounds.minY - by * 16D, 0D, 16D);
                    var localMaxY = Math.clamp(bounds.maxY - by * 16D, 0D, 16D);

                    if(localMaxY == localMinY) {
                        localMaxY = Math.min(16D, localMinY + .1D);
                    }

                    for(var bz = minZ; bz <= maxZ; bz++) {
                        var localMinZ = Math.clamp(bounds.minZ - bz * 16D, 0D, 16D);
                        var localMaxZ = Math.clamp(bounds.maxZ - bz * 16D, 0D, 16D);

                        if(localMaxZ == localMinZ) {
                            localMaxZ = Math.min(16D, localMinZ + .1D);
                        }

                        var box = new VoxelBox(
                                localMinX, localMinY, localMinZ,
                                localMaxX, localMaxY, localMaxZ
                        );

                        var list = cellBoxes.computeIfAbsent(
                                new BlockPos(bx, by, bz),
                                _ -> new ArrayList<>()
                        );

                        if(!list.contains(box)) {
                            list.add(box);
                        }
                    }
                }
            }

            if(element.rotation == null) {
                unrotatedNorth = Shapes.or(unrotatedNorth, element.toShape());
            } else {
                rotatedBoxes.add(element);
            }
        }

        var cells = cellBoxes.entrySet()
                .stream()
                .sorted(Map.Entry.comparingByKey(CELL_ORDER))
                .map(entry -> new DerivedCell(entry.getKey(), List.copyOf(entry.getValue())))
                .toList();

        return new DerivedModel(cells, unrotatedNorth.optimize(), List.copyOf(rotatedBoxes));
    }

    private static int cellIndex(double min, double max, boolean isMin) {
        var span = max - min;

        if(span <= 1.0E-5D) {
            var pos = min > 0D ? min - 1.0E-5D : min;
            return Mth.floor(pos / 16D);
        }

        if(isMin) {
            var insetMin = Math.min(min + CELL_TOLERANCE, max - 1.0E-5D);
            return Mth.floor(insetMin / 16D);
        }

        var insetMax = Math.max(max - CELL_TOLERANCE, min + 1.0E-5D);
        return Mth.ceil(insetMax / 16D) - 1;
    }

    private static List<VoxelBox> resolveElements(Function<Identifier, @Nullable JsonObject> jsonLoader, Identifier modelId, int depth) {
        if(depth > 8) {
            return List.of();
        }

        var json = jsonLoader.apply(modelId);

        if(json == null) {
            return List.of();
        }

        if(json.has("elements")) {
            var list = new ArrayList<VoxelBox>();

            for(var element : GsonHelper.getAsJsonArray(json, "elements")) {
                var obj = element.getAsJsonObject();
                var from = GsonHelper.getAsJsonArray(obj, "from");
                var to = GsonHelper.getAsJsonArray(obj, "to");
                BoxRotation rotation = null;

                if(obj.has("rotation")) {
                    var rotationObj = GsonHelper.getAsJsonObject(obj, "rotation");
                    var angle = GsonHelper.getAsFloat(rotationObj, "angle", 0F);

                    if(angle != 0F) {
                        var origin = GsonHelper.getAsJsonArray(rotationObj, "origin");
                        var axis = Direction.Axis.byName(GsonHelper.getAsString(rotationObj, "axis"));
                        var rescale = GsonHelper.getAsBoolean(rotationObj, "rescale", false);

                        if(axis != null) {
                            rotation = new BoxRotation(
                                    GsonHelper.convertToDouble(origin.get(0), "origin[0]"),
                                    GsonHelper.convertToDouble(origin.get(1), "origin[1]"),
                                    GsonHelper.convertToDouble(origin.get(2), "origin[2]"),
                                    axis,
                                    angle,
                                    rescale
                            );
                        }
                    }
                }

                list.add(new VoxelBox(
                        GsonHelper.convertToDouble(from.get(0), "from[0]"),
                        GsonHelper.convertToDouble(from.get(1), "from[1]"),
                        GsonHelper.convertToDouble(from.get(2), "from[2]"),
                        GsonHelper.convertToDouble(to.get(0), "to[0]"),
                        GsonHelper.convertToDouble(to.get(1), "to[1]"),
                        GsonHelper.convertToDouble(to.get(2), "to[2]"),
                        rotation
                ));
            }

            return list;
        }

        if(json.has("parent")) {
            var parentId = Identifier.parse(GsonHelper.getAsString(json, "parent"));
            return resolveElements(jsonLoader, parentId, depth + 1);
        }

        return List.of();
    }

    public record DerivedModel(
            List<DerivedCell> cells,
            VoxelShape unrotatedOutlineNorth,
            List<VoxelBox> rotatedBoxes
    ) {}

    public record DerivedCell(BlockPos offset, List<VoxelBox> boxes) {
        public DerivedCell {
            offset = offset.immutable();
        }

        public VoxelShape combinedShape() {
            return boxes.stream()
                    .map(VoxelBox::toShape)
                    .reduce(Shapes.empty(), Shapes::or)
                    .optimize();
        }
    }

    public record VoxelBox(
            double minX, double minY, double minZ,
            double maxX, double maxY, double maxZ,
            @Nullable BoxRotation rotation
    ) {
        public VoxelBox(
                double minX, double minY, double minZ,
                double maxX, double maxY, double maxZ
        ) {
            this(minX, minY, minZ, maxX, maxY, maxZ, null);
        }

        public VoxelShape toShape() {
            return Block.box(minX, minY, minZ, maxX, maxY, maxZ);
        }

        public VoxelBox rotatedBounds() {
            if(rotation == null || rotation.angle == 0F) {
                return this;
            }

            var origin = new Vector3f((float) rotation.originX, (float) rotation.originY, (float) rotation.originZ);
            var mat = new Matrix4f().translate(origin);

            var radians = (float) Math.toRadians(rotation.angle);

            switch(rotation.axis) {
                case X -> mat.rotateX(radians);
                case Y -> mat.rotateY(radians);
                case Z -> mat.rotateZ(radians);
            }

            mat.translate(origin.mul(-1F, new Vector3f()));

            var min = new Vector3f(Float.POSITIVE_INFINITY);
            var max = new Vector3f(Float.NEGATIVE_INFINITY);
            var corner = new Vector3f();

            var xs = new double[] { minX, maxX };
            var ys = new double[] { minY, maxY };
            var zs = new double[] { minZ, maxZ };

            for(var x : xs) {
                for(var y : ys) {
                    for(var z : zs) {
                        corner.set(x, y, z);
                        mat.transformPosition(corner);
                        min.min(corner);
                        max.max(corner);
                    }
                }
            }

            return new VoxelBox(
                    min.x, min.y, min.z,
                    max.x, max.y, max.z
            );
        }
    }

    public record BoxRotation(
            double originX, double originY, double originZ,
            Direction.Axis axis, float angle, boolean rescale
    ) {}
}
