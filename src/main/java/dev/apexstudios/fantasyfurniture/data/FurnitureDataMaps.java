package dev.apexstudios.fantasyfurniture.data;

import dev.apexstudios.fantasyfurniture.FantasyFurniture;
import dev.apexstudios.fantasyfurniture.block.FurnitureBlockHelper;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.TypedInstance;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.DataMapsUpdatedEvent;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;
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
    private static volatile Map<Block, OutlineData> OUTLINE_CACHE = Map.of();

    public static void register() {
        FantasyFurniture.REGISTREE.events().addListener(RegisterDataMapTypesEvent.class, event -> event.register(FURNITURE));

        NeoForge.EVENT_BUS.addListener(DataMapsUpdatedEvent.class, event -> event.ifRegistry(Registries.BLOCK, registry -> {
            var newCellCache = new HashMap<Block, List<BlockPos>>();
            var newCollisionCache = new HashMap<Block, Long2ObjectMap<Map<Direction, VoxelShape>>>();
            var newMasterCache = new HashMap<Block, Map<Direction, VoxelShape>>();
            var newOutlineCache = new HashMap<Block, OutlineData>();

            registry.getDataMap(FURNITURE).forEach((key, definition) -> {
                var block = registry.getValue(key);

                if(block == null) {
                    return;
                }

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

                newCellCache.put(block, List.copyOf(offsets));
                newCollisionCache.put(block, Long2ObjectMaps.unmodifiable(cellMap));
                newMasterCache.put(block, Shapes.rotateHorizontal(combinedNorth.optimize()));

                newOutlineCache.put(block, new OutlineData(
                        Shapes.rotateHorizontal(derivedModel.unrotatedOutlineNorth()),
                        derivedModel.rotatedBoxes()
                ));
            });

            CELL_CACHE = Map.copyOf(newCellCache);
            COLLISION_SHAPE_CACHE = Map.copyOf(newCollisionCache);
            MASTER_SHAPE_CACHE = Map.copyOf(newMasterCache);
            OUTLINE_CACHE = Map.copyOf(newOutlineCache);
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

    public static @Nullable OutlineData getOutline(Block block) {
        return OUTLINE_CACHE.get(block);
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

    public record OutlineData(
            Map<Direction, VoxelShape> unrotatedShapes,
            List<FurnitureShapeDeriver.VoxelBox> rotatedBoxes
    ) {}
}
