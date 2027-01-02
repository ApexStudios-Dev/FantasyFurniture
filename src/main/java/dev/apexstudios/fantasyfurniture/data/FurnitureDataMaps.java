package dev.apexstudios.fantasyfurniture.data;

import dev.apexstudios.fantasyfurniture.FantasyFurniture;
import dev.apexstudios.fantasyfurniture.block.FurnitureBlockHelper;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.TypedInstance;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.DataMapsUpdatedEvent;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

public final class FurnitureDataMaps {
    public static final Identifier ID = FantasyFurniture.REGISTREE.identifier("furniture");

    public static final DataMapType<Block, FurnitureDefinition> FURNITURE = DataMapType
            .builder(ID, Registries.BLOCK, FurnitureDefinition.CODEC)
            .synced(FurnitureDefinition.NETWORK_CODEC, true)
            .build();

    private static volatile Map<Block, List<BlockPos>> CELL_CACHE = Map.of();
    private static volatile Map<Block, Map<Direction, VoxelShape>> MASTER_SHAPE_CACHE = Map.of();
    private static volatile Map<Block, Long2ObjectMap<@Nullable Map<Direction, VoxelShape>>> COLLISION_SHAPE_CACHE = Map.of();
    private static volatile Map<Block, Map<Direction, List<LineSegment>>> OUTLINE_CACHE = Map.of();
    private static volatile Map<Identifier, List<BlockPos>> MODEL_CELL_CACHE = Map.of();

    public static void register() {
        FantasyFurniture.REGISTREE.events().addListener(RegisterDataMapTypesEvent.class, event -> event.register(FURNITURE));

        NeoForge.EVENT_BUS.addListener(DataMapsUpdatedEvent.class, event -> event.ifRegistry(Registries.BLOCK, registry -> {
            var newCellCache = new ConcurrentHashMap<Block, List<BlockPos>>();
            var newCollisionCache = new ConcurrentHashMap<Block, Long2ObjectMap<Map<Direction, VoxelShape>>>();
            var newMasterCache = new ConcurrentHashMap<Block, Map<Direction, VoxelShape>>();
            var newOutlineCache = new ConcurrentHashMap<Block, Map<Direction, List<LineSegment>>>();
            var newModelCellCache = new ConcurrentHashMap<Identifier, List<BlockPos>>();

            var entries = new ArrayList<Map.Entry<Block, FurnitureDefinition>>();
            registry.getDataMap(FURNITURE).forEach((key, definition) -> {
                var block = registry.getValue(key);
                if(block != null) {
                    entries.add(Map.entry(block, definition));
                }
            });

            entries.parallelStream().forEach(entry -> {
                var block = entry.getKey();
                var definition = entry.getValue();

                var derivedModel = FurnitureShapeDeriver.deriveFromResourceManager(definition.model());
                var derivedCells = derivedModel.cells();

                var offsets = new ArrayList<BlockPos>(derivedCells.size());
                var cellMap = new Long2ObjectOpenHashMap<Map<Direction, VoxelShape>>();
                var combinedNorth = Shapes.empty();

                for(var cell : derivedCells) {
                    var offset = cell.offset();
                    offsets.add(offset);

                    var rotated = Shapes.rotateHorizontal(cell.combinedShape());
                    cellMap.put(offset.asLong(), rotated);

                    var cellNorth = rotated.getOrDefault(Direction.NORTH, Shapes.empty());
                    combinedNorth = Shapes.or(combinedNorth, cellNorth.move(offset));
                }

                var immutableOffsets = List.copyOf(offsets);
                newCellCache.put(block, immutableOffsets);
                newModelCellCache.put(definition.model(), immutableOffsets);
                newCollisionCache.put(block, Long2ObjectMaps.unmodifiable(cellMap));
                newMasterCache.put(block, Shapes.rotateHorizontal(combinedNorth.optimize()));
                newOutlineCache.put(block, buildOutlineEdges(derivedModel.unrotatedOutlineNorth(), derivedModel.rotatedBoxes()));
            });

            CELL_CACHE = Map.copyOf(newCellCache);
            COLLISION_SHAPE_CACHE = Map.copyOf(newCollisionCache);
            MASTER_SHAPE_CACHE = Map.copyOf(newMasterCache);
            OUTLINE_CACHE = Map.copyOf(newOutlineCache);
            MODEL_CELL_CACHE = Map.copyOf(newModelCellCache);
        }));
    }

    public static @Nullable FurnitureDefinition get(TypedInstance<Block> instance) {
        return instance.getData(FURNITURE);
    }

    public static @Nullable FurnitureDefinition get(Block block) {
        return get(block.builtInRegistryHolder());
    }

    public static @Nullable FurnitureDefinition get(Holder<Block> holder) {
        return holder.getData(FURNITURE);
    }

    public static List<BlockPos> getCells(Block block) {
        return CELL_CACHE.getOrDefault(block, List.of(BlockPos.ZERO));
    }

    public static List<BlockPos> getCells(Identifier modelId) {
        return MODEL_CELL_CACHE.getOrDefault(modelId, List.of(BlockPos.ZERO));
    }

    public static @Nullable List<LineSegment> getOutlineEdges(Block block, Direction facing) {
        var map = OUTLINE_CACHE.get(block);
        return map != null ? map.get(facing) : null;
    }

    public static VoxelShape getShape(Block block, BlockPos localOffset, Direction facing, boolean outline) {
        if(outline) {
            return getOutlineShape(block, localOffset, facing);
        } else {
            return getCollisionShape(block, localOffset, facing);
        }
    }

    public static VoxelShape getOutlineShape(Block block, BlockPos localOffset, Direction facing) {
        var dirMap = MASTER_SHAPE_CACHE.get(block);

        if(dirMap == null) {
            return Shapes.block();
        }

        var masterShape = dirMap.getOrDefault(facing, Shapes.block());
        var rotatedOffset = FurnitureBlockHelper.rotateOffset(localOffset, facing);

        return masterShape.move(-rotatedOffset.getX(), -rotatedOffset.getY(), -rotatedOffset.getZ());
    }

    public static VoxelShape getCollisionShape(Block block, BlockPos localOffset, Direction facing) {
        var cellMap = COLLISION_SHAPE_CACHE.get(block);

        if(cellMap == null) {
            return Shapes.block();
        }

        var dirMap = cellMap.get(localOffset.asLong());

        if(dirMap == null) {
            return Shapes.block();
        }

        return dirMap.getOrDefault(facing, Shapes.block());
    }

    private static Map<Direction, List<LineSegment>> buildOutlineEdges(
            VoxelShape unrotatedNorth,
            List<FurnitureShapeDeriver.VoxelBox> rotatedBoxes
    ) {
        var unrotatedAabbs = unrotatedNorth.toAabbs();
        var northEdges = new ArrayList<LineSegment>();
        var preparedBoxes = rotatedBoxes.stream().map(PreparedRotatedBox::of).toList();
        var scratch = new Vector3f();

        unrotatedNorth.forAllEdges((x1, y1, z1, x2, y2, z2) -> {
            var a = new Vector3f((float) x1, (float) y1, (float) z1);
            var b = new Vector3f((float) x2, (float) y2, (float) z2);

            if(rotatedBoxes.isEmpty()) {
                northEdges.add(new LineSegment(a.x(), a.y(), a.z(), b.x(), b.y(), b.z()));
            } else {
                clipSegment(a, b, List.of(), preparedBoxes, -1, scratch, northEdges);
            }
        });

        var edgeIndices = new int[][] {
                {0, 1}, {2, 3}, {4, 5}, {6, 7},
                {0, 2}, {1, 3}, {4, 6}, {5, 7},
                {0, 4}, {1, 5}, {2, 6}, {3, 7}
        };

        for(var boxIndex = 0; boxIndex < rotatedBoxes.size(); boxIndex++) {
            var corners = computeCorners(rotatedBoxes.get(boxIndex));

            for(var pair : edgeIndices) {
                clipSegment(corners[pair[0]], corners[pair[1]], unrotatedAabbs, preparedBoxes, boxIndex, scratch, northEdges);
            }
        }

        if(northEdges.isEmpty()) {
            return Map.of();
        }

        var map = new EnumMap<Direction, List<LineSegment>>(Direction.class);

        for(var dir : Direction.Plane.HORIZONTAL) {
            var list = new ArrayList<LineSegment>(northEdges.size());

            for(var seg : northEdges) {
                list.add(seg.rotate(dir));
            }

            map.put(dir, List.copyOf(list));
        }

        return Collections.unmodifiableMap(map);
    }

    private static Vector3f[] computeCorners(FurnitureShapeDeriver.VoxelBox box) {
        var mat = new Matrix4f();
        var rot = box.rotation();

        if(rot != null && rot.angle() != 0F) {
            var ox = (float) (rot.originX() / 16D);
            var oy = (float) (rot.originY() / 16D);
            var oz = (float) (rot.originZ() / 16D);
            mat.translate(ox, oy, oz);

            var rad = (float) Math.toRadians(rot.angle());

            switch(rot.axis()) {
                case X -> mat.rotateX(rad);
                case Y -> mat.rotateY(rad);
                case Z -> mat.rotateZ(rad);
            }

            if(rot.rescale()) {
                var scale = 1F / (float) Math.cos(rad);

                switch(rot.axis()) {
                    case X -> mat.scale(1F, scale, scale);
                    case Y -> mat.scale(scale, 1F, scale);
                    case Z -> mat.scale(scale, scale, 1F);
                }
            }

            mat.translate(-ox, -oy, -oz);
        }

        var xs = new float[] {(float) (box.minX() / 16D), (float) (box.maxX() / 16D)};
        var ys = new float[] {(float) (box.minY() / 16D), (float) (box.maxY() / 16D)};
        var zs = new float[] {(float) (box.minZ() / 16D), (float) (box.maxZ() / 16D)};
        var corners = new Vector3f[8];
        var idx = 0;

        for(var x : xs) {
            for(var y : ys) {
                for(var z : zs) {
                    corners[idx++] = mat.transformPosition(new Vector3f(x, y, z));
                }
            }
        }

        return corners;
    }

    private static void clipSegment(
            Vector3f a,
            Vector3f b,
            List<AABB> unrotatedAabbs,
            List<PreparedRotatedBox> preparedBoxes,
            int selfIndex,
            Vector3f scratch,
            List<LineSegment> out
    ) {
        var steps = 64;
        var eps = -1.0E-5F;
        Vector3f segStart = null;
        var prevOccluded = isPointOccluded(a.x(), a.y(), a.z(), unrotatedAabbs, preparedBoxes, selfIndex, scratch, eps);

        if(!prevOccluded) {
            segStart = new Vector3f(a);
        }

        for(var i = 1; i <= steps; i++) {
            var tPrev = (float) (i - 1) / steps;
            var tCurr = (float) i / steps;
            var px = Mth.lerp(tCurr, a.x(), b.x());
            var py = Mth.lerp(tCurr, a.y(), b.y());
            var pz = Mth.lerp(tCurr, a.z(), b.z());
            var currOccluded = isPointOccluded(px, py, pz, unrotatedAabbs, preparedBoxes, selfIndex, scratch, eps);

            if(currOccluded != prevOccluded) {
                var tHit = refineBoundary(a, b, tPrev, tCurr, prevOccluded, unrotatedAabbs, preparedBoxes, selfIndex, scratch, eps);
                var hitPoint = new Vector3f(
                        Mth.lerp(tHit, a.x(), b.x()),
                        Mth.lerp(tHit, a.y(), b.y()),
                        Mth.lerp(tHit, a.z(), b.z())
                );

                if(prevOccluded) {
                    segStart = hitPoint;
                } else if(segStart != null) {
                    out.add(new LineSegment(segStart.x(), segStart.y(), segStart.z(), hitPoint.x(), hitPoint.y(), hitPoint.z()));
                    segStart = null;
                }

                prevOccluded = currOccluded;
            }
        }

        if(segStart != null) {
            out.add(new LineSegment(segStart.x(), segStart.y(), segStart.z(), b.x(), b.y(), b.z()));
        }
    }

    private static float refineBoundary(
            Vector3f a,
            Vector3f b,
            float tOccludedOrClearStart,
            float tEnd,
            boolean startOccluded,
            List<AABB> unrotatedAabbs,
            List<PreparedRotatedBox> preparedBoxes,
            int selfIndex,
            Vector3f scratch,
            float eps
    ) {
        var lo = tOccludedOrClearStart;
        var hi = tEnd;

        for(var iter = 0; iter < 8; iter++) {
            var mid = (lo + hi) * .5F;
            var mx = Mth.lerp(mid, a.x(), b.x());
            var my = Mth.lerp(mid, a.y(), b.y());
            var mz = Mth.lerp(mid, a.z(), b.z());

            if(isPointOccluded(mx, my, mz, unrotatedAabbs, preparedBoxes, selfIndex, scratch, eps) == startOccluded) {
                lo = mid;
            } else {
                hi = mid;
            }
        }

        return (lo + hi) * .5F;
    }

    private static boolean isPointOccluded(
            float px,
            float py,
            float pz,
            List<AABB> unrotatedAabbs,
            List<PreparedRotatedBox> preparedBoxes,
            int selfIndex,
            Vector3f scratch,
            float eps
    ) {
        for(var aabb : unrotatedAabbs) {
            if(px > aabb.minX + eps && px < aabb.maxX - eps &&
                    py > aabb.minY + eps && py < aabb.maxY - eps &&
                    pz > aabb.minZ + eps && pz < aabb.maxZ - eps) {
                return true;
            }
        }

        for(var j = 0; j < preparedBoxes.size(); j++) {
            if(j == selfIndex) {
                continue;
            }

            if(preparedBoxes.get(j).contains(scratch, px, py, pz, eps)) {
                return true;
            }
        }

        return false;
    }

    public record LineSegment(float x1, float y1, float z1, float x2, float y2, float z2) {
        public LineSegment rotate(Direction facing) {
            return switch(facing) {
                case EAST -> new LineSegment(1F - z1, y1, x1, 1F - z2, y2, x2);
                case SOUTH -> new LineSegment(1F - x1, y1, 1F - z1, 1F - x2, y2, 1F - z2);
                case WEST -> new LineSegment(z1, y1, 1F - x1, z2, y2, 1F - x2);
                default -> this;
            };
        }
    }

    private record PreparedRotatedBox(
            @Nullable Matrix4f inverseTransform,
            double minX, double minY, double minZ,
            double maxX, double maxY, double maxZ
    ) {
        static PreparedRotatedBox of(FurnitureShapeDeriver.VoxelBox box) {
            var rot = box.rotation();
            Matrix4f inv = null;

            if(rot != null && rot.angle() != 0F) {
                var ox = (float) (rot.originX() / 16D);
                var oy = (float) (rot.originY() / 16D);
                var oz = (float) (rot.originZ() / 16D);
                inv = new Matrix4f().translate(ox, oy, oz);
                var rad = (float) Math.toRadians(rot.angle());

                switch(rot.axis()) {
                    case X -> inv.rotateX(-rad);
                    case Y -> inv.rotateY(-rad);
                    case Z -> inv.rotateZ(-rad);
                }

                if(rot.rescale()) {
                    var scale = (float) Math.cos(rad);
                    switch(rot.axis()) {
                        case X -> inv.scale(1F, scale, scale);
                        case Y -> inv.scale(scale, 1F, scale);
                        case Z -> inv.scale(scale, scale, 1F);
                    }
                }

                inv.translate(-ox, -oy, -oz);
            }

            return new PreparedRotatedBox(
                    inv,
                    box.minX() / 16D, box.minY() / 16D, box.minZ() / 16D,
                    box.maxX() / 16D, box.maxY() / 16D, box.maxZ() / 16D
            );
        }

        boolean contains(Vector3f scratch, float px, float py, float pz, float eps) {
            scratch.set(px, py, pz);

            if(inverseTransform != null) {
                inverseTransform.transformPosition(scratch);
            }

            return scratch.x() > minX + eps && scratch.x() < maxX - eps &&
                    scratch.y() > minY + eps && scratch.y() < maxY - eps &&
                    scratch.z() > minZ + eps && scratch.z() < maxZ - eps;
        }
    }
}
