package dev.apexstudios.fantasyfurniture.data;

import com.mojang.serialization.Codec;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import org.jspecify.annotations.Nullable;

public enum PlacementRotation implements StringRepresentable {
    NONE("none"),
    HORIZONTAL("horizontal"),
    HORIZONTAL_OPPOSITE("horizontal_opposite");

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
        };
    }

    public Direction resolveFacing(@Nullable LivingEntity entity) {
        if(entity == null) {
            return Direction.NORTH;
        }

        return switch(this) {
            case NONE -> Direction.NORTH;
            case HORIZONTAL -> entity.getDirection();
            case HORIZONTAL_OPPOSITE -> entity.getDirection().getOpposite();
        };
    }
}
