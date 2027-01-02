package dev.apexstudios.fantasyfurniture.block;

import dev.apexstudios.fantasyfurniture.FurnitureRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.model.data.ModelData;
import net.neoforged.neoforge.model.data.ModelProperty;

public class FurnitureBlockEntity extends BlockEntity {
    public static final ModelProperty<BlockPos> LOCAL_OFFSET = new ModelProperty<>();
    public static final ModelProperty<Direction> FACING = new ModelProperty<>();

    public static final String TAG_MASTER_POS = "master_pos";
    public static final String TAG_LOCAL_OFFSET = "local_offset";
    public static final String TAG_FACING = "facing";

    private BlockPos masterPos;
    private BlockPos localOffset = BlockPos.ZERO;
    private Direction facing = Direction.NORTH;

    public FurnitureBlockEntity(BlockPos pos, BlockState blockState) {
        super(FurnitureRegistry.BLOCK_ENTITY.value(), pos, blockState);

        this.masterPos = pos;
    }

    public final BlockPos getMasterPos() {
        return masterPos;
    }

    public final BlockPos getLocalOffset() {
        return localOffset;
    }

    public Direction getFacing() {
        return facing;
    }

    public void setup(BlockPos masterPos, BlockPos localOffset, Direction facing) {
        this.masterPos = masterPos.immutable();
        this.localOffset = localOffset.immutable();
        this.facing = facing;

        setChanged();
        notifyClients();
    }

    public void notifyClients() {
        requestModelDataUpdate();

        if(level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);

        masterPos = input.read(TAG_MASTER_POS, BlockPos.CODEC).orElse(worldPosition);
        localOffset = input.read(TAG_LOCAL_OFFSET, BlockPos.CODEC).orElse(BlockPos.ZERO);
        facing = input.read(TAG_FACING, Direction.CODEC).orElse(Direction.NORTH);

        notifyClients();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);

        output.store(TAG_MASTER_POS, BlockPos.CODEC, masterPos);
        output.store(TAG_LOCAL_OFFSET, BlockPos.CODEC, localOffset);
        output.store(TAG_FACING, Direction.CODEC, facing);
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public ModelData getModelData() {
        return ModelData.builder()
                .with(LOCAL_OFFSET, localOffset)
                .with(FACING, facing)
                .build();
    }
}
