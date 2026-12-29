package dev.apexstudios.fantasyfurniture.block;

import dev.apexstudios.fantasyfurniture.FurnitureRegistry;
import net.minecraft.core.BlockPos;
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
    public static final String TAG_MASTER_POS = "master_pos";
    public static final String TAG_LOCAL_OFFSET = "local_offset";

    private BlockPos masterPos;
    private BlockPos localOffset = BlockPos.ZERO;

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

    public void setup(BlockPos masterPos, BlockPos localOffset) {
        this.masterPos = masterPos.immutable();
        this.localOffset = localOffset.immutable();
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

        notifyClients();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);

        output.store(TAG_MASTER_POS, BlockPos.CODEC, masterPos);
        output.store(TAG_LOCAL_OFFSET, BlockPos.CODEC, localOffset);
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
        return ModelData.of(LOCAL_OFFSET, localOffset);
    }
}
