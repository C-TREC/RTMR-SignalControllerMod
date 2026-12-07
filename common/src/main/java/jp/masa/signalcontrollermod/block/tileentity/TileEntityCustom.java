package jp.masa.signalcontrollermod.block.tileentity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 1.7.10 TileEntityCustom: the description packet is the full writeToNBT, read on the client with readFromNBT
 * (= 1.20.4 update tag / ClientboundBlockEntityDataPacket + load).
 */
public abstract class TileEntityCustom extends BlockEntity {
    protected TileEntityCustom(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** 1.7.10 readFromNBT (after the base data) */
    public void readFromNBT(CompoundTag nbt) {
    }

    /** 1.7.10 writeToNBT (after the base data) */
    public void writeToNBT(CompoundTag nbt) {
    }

    @Override
    public final void load(CompoundTag tag) {
        super.load(tag);
        this.readFromNBT(tag);
    }

    @Override
    protected final void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        this.writeToNBT(tag);
    }

    /** 1.7.10 updateEntity (the block's ticker calls it on the server; the 1.7.10 body only acted there) */
    public void updateEntity() {
    }

    @Override
    public final Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public final CompoundTag getUpdateTag() {
        return this.saveWithoutMetadata();
    }

    /** NGTUtil.sendPacketToClient(tile) of 1.7.10 = worldObj.markBlockForUpdate: send the description packet */
    public void sendPacketToClient() {
        if (this.level != null) {
            BlockState state = this.getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, state, state, 3);
        }
    }
}
