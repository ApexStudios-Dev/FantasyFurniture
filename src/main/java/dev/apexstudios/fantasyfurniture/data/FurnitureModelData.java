package dev.apexstudios.fantasyfurniture.data;

import dev.apexstudios.fantasyfurniture.FurnitureRegistry;
import dev.apexstudios.fantasyfurniture.block.FurnitureBlockHelper;
import dev.apexstudios.fantasyfurniture.util.FurnitureModelHelper;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.Optionull;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.datamaps.DataMapsUpdatedEvent;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

public final class FurnitureModelData {
    private static final Map<Identifier, GeometryData> CACHE = new ConcurrentHashMap<>();
    private static final Set<Identifier> MISSING = ConcurrentHashMap.newKeySet();
    private static final List<BlockPos> DEFAULT_CELLS = List.of(BlockPos.ZERO);

    private static final int[][] EDGE_INDICES = new int[][] {
            { 0, 1 }, { 2, 3 }, { 4, 5 }, { 6, 7 },
            { 0, 2 }, { 1, 3 }, { 4, 6 }, { 5, 7 },
            { 0, 4 }, { 1, 5 }, { 2, 6 }, { 3, 7 }
    };

    public static void register() {
        NeoForge.EVENT_BUS.addListener(DataMapsUpdatedEvent.class, event -> event.ifRegistry(Registries.BLOCK, registry -> {
            clear();

            registry.getDataMap(FurnitureRegistry.DATA_MAP)
                    .values()
                    .parallelStream()
                    .map(FurnitureDefinition::model)
                    .forEach(FurnitureModelData::get);
        }));
    }

    public static void clear() {
        CACHE.clear();
        MISSING.clear();
    }

    public static boolean exists(Identifier modelId) {
        if(CACHE.containsKey(modelId)) {
            return true;
        }

        if(MISSING.contains(modelId)) {
            return false;
        }

        return FurnitureModelHelper.parseModel(modelId, _ -> Boolean.TRUE) != null;
    }

    public static @Nullable GeometryData get(Identifier modelId) {
        var cached = CACHE.get(modelId);

        if(cached != null) {
            return cached;
        }

        if(MISSING.contains(modelId)) {
            return null;
        }

        var computed = compute(modelId);

        if(computed == null) {
            MISSING.add(modelId);
            return null;
        }

        CACHE.put(modelId, computed);
        return computed;
    }

    public static List<BlockPos> getCells(Identifier modelId) {
        return Optionull.mapOrDefault(get(modelId), GeometryData::cells, DEFAULT_CELLS);
    }

    public static @Nullable List<LineSegment> getOutlineEdges(Identifier modelId, Direction facing) {
        return Optionull.map(get(modelId), data -> data.outlineEdges.get(facing));
    }

    public static VoxelShape getShape(Identifier modelId, BlockPos localOffset, Direction facing, boolean outline) {
        var data = get(modelId);

        if(data == null) {
            return Shapes.block();
        }

        if(outline) {
            var masterShape = data.masterOutlineShapes.getOrDefault(facing, Shapes.block());
            var rotatedOffset = FurnitureBlockHelper.rotateOffset(localOffset, facing);
            return masterShape.move(rotatedOffset.multiply(-1));
        } else {
            var dirMap = data.cellCollisionShapes.get(localOffset.asLong());
            return dirMap.getOrDefault(facing, Shapes.block());
        }
    }

    private static @Nullable GeometryData compute(Identifier modelId) {
        if(!exists(modelId)) {
            return null;
        }

        var derivedModel = FurnitureShapeDeriver.deriveFromResourceManager(modelId);
        var derivedCells = derivedModel.cells();
        var offsets = new ArrayList<BlockPos>(derivedCells.size());
        var cellMap = new Long2ObjectOpenHashMap<Map<Direction, VoxelShape>>();
        cellMap.defaultReturnValue(Map.of());
        var combinedNorth = Shapes.empty();

        for(var cell : derivedCells) {
            var offset = cell.offset();
            var rotated = Shapes.rotateHorizontal(cell.combinedShape());
            var cellNorth = rotated.get(Direction.NORTH);

            offsets.add(offset);
            cellMap.put(offset.asLong(), rotated);
            combinedNorth = Shapes.or(combinedNorth, cellNorth.move(offset));
        }

        return new GeometryData(
                offsets,
                Shapes.rotateHorizontal(combinedNorth.optimize()),
                cellMap,
                buildOutlineEdges(derivedModel.unrotatedOutlineNorth(), derivedModel.rotatedBoxes())
        );
    }

    private static Map<Direction, List<LineSegment>> buildOutlineEdges(
            VoxelShape unrotatedNorth,
            List<FurnitureShapeDeriver.VoxelBox> rotatedBoxes
    ) {
        var unrotatedAABBs = unrotatedNorth.toAabbs();
        var northEdges = new ArrayList<LineSegment>();
        var preparedBoxes = rotatedBoxes.stream().map(PreparedRotatedBox::of).toList();
        var scratch = new Vector3f();

        unrotatedNorth.forAllEdges((x1, y1, z1, x2, y2, z2) -> {
            var a = new Vector3f((float) x1, (float) y1, (float) z1);
            var b = new Vector3f((float) x2, (float) y2, (float) z2);

            if(preparedBoxes.isEmpty()) {
                northEdges.add(new LineSegment(a, b));
            } else {
                clipSegment(a, b, List.of(), preparedBoxes, -1, scratch, northEdges);
            }
        });

        for(var i = 0; i < rotatedBoxes.size(); i++) {
            var corners = computeCorners(rotatedBoxes.get(i));

            for(var pair : EDGE_INDICES) {
                clipSegment(corners[pair[0]], corners[pair[1]], unrotatedAABBs, preparedBoxes, i, scratch, northEdges);
            }
        }

        if(northEdges.isEmpty()) {
            return Map.of();
        }

        var map = new EnumMap<Direction, List<LineSegment>>(Direction.class);

        for(var dir : Direction.Plane.HORIZONTAL) {
            var list = new ArrayList<LineSegment>(northEdges.size());

            for(var segment : northEdges) {
                list.add(segment.rotate(dir));
            }

            map.put(dir, List.copyOf(list));
        }

        return Collections.unmodifiableMap(map);
    }

    private static Vector3fc[] computeCorners(FurnitureShapeDeriver.VoxelBox box) {
        var mat = rotationMatrix(box.rotation(), false);
        var xs = new float[] { (float) (box.minX() / 16D), (float) (box.maxX() / 16D) };
        var ys = new float[] { (float) (box.minY() / 16D), (float) (box.maxY() / 16D) };
        var zs = new float[] { (float) (box.minZ() / 16D), (float) (box.maxZ() / 16D) };
        var corners = new Vector3f[8];
        var index = 0;

        for(var x : xs) {
            for(var y : ys) {
                for(var z : zs) {
                    corners[index++] = mat.transformPosition(new Vector3f(x, y, z));
                }
            }
        }

        return corners;
    }

    private static void clipSegment(
            Vector3fc a,
            Vector3fc b,
            List<AABB> unrotatedAABBs,
            List<PreparedRotatedBox> preparedBoxes,
            int selfIndex,
            Vector3f scratch,
            List<LineSegment> out
    ) {
        var steps = 64;
        var eps = -1.0E-5F;
        Vector3f start = null;
        var prevOccluded = isPointOccluded(a, unrotatedAABBs, preparedBoxes, selfIndex, scratch, eps);

        if(!prevOccluded) {
            start = new Vector3f(a);
        }

        for(var i = 1; i <= steps; i++) {
            var tPrev = (float) (i - 1) / steps;
            var tCurrent = (float) i / steps;
            var p = a.lerp(b, tCurrent, new Vector3f());
            var currentOccluded = isPointOccluded(p, unrotatedAABBs, preparedBoxes, selfIndex, scratch, eps);

            if(currentOccluded != prevOccluded) {
                var tHit = refineBoundary(a, b, tPrev, tCurrent, prevOccluded, unrotatedAABBs, preparedBoxes, selfIndex, scratch, eps);
                var hitPoint = a.lerp(b, tHit, new Vector3f());

                if(prevOccluded) {
                    start = hitPoint;
                } else if(start != null) {
                    out.add(new LineSegment(start, hitPoint));
                    start = null;
                }

                prevOccluded = currentOccluded;
            }
        }

        if(start != null) {
            out.add(new LineSegment(start, b));
        }
    }

    private static float refineBoundary(
            Vector3fc a,
            Vector3fc b,
            float tOccludedOrClearStart,
            float tEnd,
            boolean startOccluded,
            List<AABB> unrotatedAABBs,
            List<PreparedRotatedBox> preparedBoxes,
            int selfIndex,
            Vector3f scratch,
            float eps
    ) {
        var lo = tOccludedOrClearStart;
        var hi = tEnd;

        for(var i = 0; i < 8; i++) {
            var mid = (lo + hi) * .5F;
            var p = a.lerp(b, mid, new Vector3f());

            if(isPointOccluded(p, unrotatedAABBs, preparedBoxes, selfIndex, scratch, eps) == startOccluded) {
                lo = mid;
            } else {
                hi = mid;
            }
        }

        return (lo + hi) * .5F;
    }

    private static boolean isPointOccluded(
            Vector3fc p,
            List<AABB> unrotatedAABBs,
            List<PreparedRotatedBox> preparedBoxes,
            int selfIndex,
            Vector3f scratch,
            float eps
    ) {
        for(var aabb : unrotatedAABBs) {
            if(p.x() > aabb.minX + eps && p.x() < aabb.maxX - eps &&
                    p.y() > aabb.minY + eps && p.y() < aabb.maxY - eps &&
                    p.z() > aabb.minZ + eps && p.z() < aabb.maxZ - eps) {
                return true;
            }
        }

        for(var i = 0; i < preparedBoxes.size(); i++) {
            if(i == selfIndex) {
                continue;
            }

            if(preparedBoxes.get(i).contains(scratch, p, eps)) {
                return true;
            }
        }

        return false;
    }

    private static Matrix4fc rotationMatrix(FurnitureShapeDeriver.@Nullable BoxRotation rotation, boolean inverse) {
        if(rotation == null || rotation.angle() == 0F) {
            return new Matrix4f();
        }

        var ox = (float) (rotation.originX() / 16D);
        var oy = (float) (rotation.originY() / 16D);
        var oz = (float) (rotation.originZ() / 16D);

        var mat = new Matrix4f().translate(ox, oy, oz);
        var rad = (float) Math.toRadians(inverse ? -rotation.angle() : rotation.angle());

        switch(rotation.axis()) {
            case X -> mat.rotateX(rad);
            case Y -> mat.rotateY(rad);
            case Z -> mat.rotateZ(rad);
        }

        if(rotation.rescale()) {
            var scale = (float) Math.cos(rad);

            if(!inverse) {
                scale = 1F / scale;
            }

            switch(rotation.axis()) {
                case X -> mat.scale(1F, scale, scale);
                case Y -> mat.scale(scale, 1F, scale);
                case Z -> mat.scale(scale, scale, 1F);
            }
        }

        return mat.translate(-ox, -oy, -oz);
    }

    public record GeometryData(
            List<BlockPos> cells,
            Map<Direction, VoxelShape> masterOutlineShapes,
            Long2ObjectMap<Map<Direction, VoxelShape>> cellCollisionShapes,
            Map<Direction, List<LineSegment>> outlineEdges
    ) {
        public GeometryData {
            cells = List.copyOf(cells);
            masterOutlineShapes = Map.copyOf(masterOutlineShapes);
            cellCollisionShapes = Long2ObjectMaps.unmodifiable(cellCollisionShapes);
            outlineEdges = Map.copyOf(outlineEdges);
        }
    }

    public record LineSegment(Vector3fc start, Vector3fc end) {
        public LineSegment rotate(Direction facing) {
            return switch(facing) {
                case EAST -> new LineSegment(
                        new Vector3f(1F - start.z(), start.y(), start.x()),
                        new Vector3f(1F - end.z(), end.y(), end.x())
                );

                case SOUTH -> new LineSegment(
                        new Vector3f(1F - start.x(), start.y(), 1F - start.z()),
                        new Vector3f(1F - end.x(), end.y(), 1F - end.z())
                );

                case WEST -> new LineSegment(
                        new Vector3f(start.z(), start.y(), 1F - start.x()),
                        new Vector3f(end.z(), end.y(), 1F - end.x())
                );

                default -> this;
            };
        }
    }

    private record PreparedRotatedBox(
            Matrix4fc inverseTransform,
            double minX, double minY, double minZ,
            double maxX, double maxY, double maxZ
    ) {
        private static PreparedRotatedBox of(FurnitureShapeDeriver.VoxelBox box) {
            return new PreparedRotatedBox(
                    rotationMatrix(box.rotation(), true),
                    box.minX() / 16D,
                    box.minY() / 16D,
                    box.minZ() / 16D,
                    box.maxX() / 16D,
                    box.maxY() / 16D,
                    box.maxZ() / 16D
            );
        }

        private boolean contains(Vector3f scratch, Vector3fc p, float eps) {
            scratch.set(p);
            inverseTransform.transformPosition(scratch);

            return scratch.x() > minX + eps && scratch.x < maxX - eps &&
                    scratch.y() > minY + eps && scratch.y < maxY - eps &&
                    scratch.z() > minZ + eps && scratch.z < maxZ - eps;
        }
    }
}
