package dev.apexstudios.fantasyfurniture.data;

import com.mojang.serialization.Codec;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.context.BlockPlaceContext;
import org.jspecify.annotations.Nullable;

public enum PlacementRotation implements StringRepresentable {
    NONE("none"),
    HORIZONTAL("horizontal"),
    HORIZONTAL_OPPOSITE("horizontal_opposite"),
    HORIZONTAL_AXIS("horizontal_axis");

    public static final Codec<PlacementRotation> CODEC = StringRepresentable.fromEnum(PlacementRotation::values);

    private final String serializedName;

    PlacementRotation(String serializedName) {
        this.serializedName = serializedName;
    }

    @Override
    public String getSerializedName() {
        return serializedName;
    }

    public Direction resolveFacing(BlockPlaceContext context) {
        return switch(this) {
            case NONE -> Direction.NORTH;
            case HORIZONTAL -> context.getHorizontalDirection();
            case HORIZONTAL_OPPOSITE -> context.getHorizontalDirection().getOpposite();
            case HORIZONTAL_AXIS -> context.getHorizontalDirection().getAxis() == Direction.Axis.X ? Direction.EAST : Direction.NORTH;
        };
    }

    public Direction resolveFacing(@Nullable Entity entity) {
        if(entity == null) {
            return Direction.NORTH;
        }

        return switch(this) {
            case NONE -> Direction.NORTH;
            case HORIZONTAL -> entity.getDirection();
            case HORIZONTAL_OPPOSITE -> entity.getDirection().getOpposite();
            case HORIZONTAL_AXIS -> entity.getDirection().getAxis() == Direction.Axis.X ? Direction.EAST : Direction.NORTH;
        };
    }
}
