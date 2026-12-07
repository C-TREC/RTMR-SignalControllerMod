package jp.masa.signalcontrollermod.network;

import io.netty.buffer.ByteBuf;
import tw.com.c_trec.rtmr.compat.net.IMessage;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public abstract class PacketTileEntity implements IMessage {
    protected int x, y, z;

    public PacketTileEntity() {

    }

    public PacketTileEntity(BlockEntity tileEntity) {
        this.x = tileEntity.getBlockPos().getX();
        this.y = tileEntity.getBlockPos().getY();
        this.z = tileEntity.getBlockPos().getZ();
    }

    @Override
    public final void toBytes(ByteBuf buffer) {
        buffer.writeInt(this.x);
        buffer.writeInt(this.y);
        buffer.writeInt(this.z);
        this.write(buffer);
    }

    protected abstract void write(ByteBuf buffer);

    @Override
    public final void fromBytes(ByteBuf buffer) {
        this.x = buffer.readInt();
        this.y = buffer.readInt();
        this.z = buffer.readInt();
        this.read(buffer);
    }

    protected abstract void read(ByteBuf buffer);

    protected BlockEntity getTileEntity(Level world) {
        return world.getBlockEntity(new BlockPos(this.x, this.y, this.z));
    }
}
