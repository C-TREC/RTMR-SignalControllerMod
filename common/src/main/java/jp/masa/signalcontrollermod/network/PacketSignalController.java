package jp.masa.signalcontrollermod.network;

import io.netty.buffer.ByteBuf;
import jp.masa.signalcontrollermod.SignalControllerCore;
import jp.masa.signalcontrollermod.block.tileentity.TileEntitySignalController;
import jp.masa.signalcontrollermod.gui.signalcontroller.SignalType;
import jp.masa.signalcontrollermod.utils.BlockPos;
import tw.com.c_trec.rtmr.compat.net.ByteBufUtils;
import tw.com.c_trec.rtmr.compat.net.IMessage;
import tw.com.c_trec.rtmr.compat.net.IMessageHandler;
import tw.com.c_trec.rtmr.compat.net.MessageContext;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.ArrayList;
import java.util.List;

/**
 * GUI → server, same fields and byte layout as 1.7.10 (discriminator 0 on channel "SignalControllerMod").
 * <p>
 * Like the original the server does not check who sends it: any player can change any SignalController in any
 * (loaded or loadable) chunk, without a distance / permission check (see README "注意事項").
 */
public class PacketSignalController extends PacketTileEntity implements IMessageHandler<PacketSignalController, IMessage> {
    private SignalType signalType;
    private List<BlockPos> nextSignal;
    private List<BlockPos> displayPos;
    private boolean above;
    private boolean last;
    private boolean repeat;
    private boolean reducedSpeed;

    public PacketSignalController() {

    }

    public PacketSignalController(BlockEntity tileEntity, SignalType signalType, boolean last, boolean repeat, boolean reducedSpeed, List<BlockPos> nextSignal, List<BlockPos> displayPos, boolean above) {
        super(tileEntity);
        this.signalType = signalType;
        this.last = last;
        this.repeat = repeat;
        this.reducedSpeed = reducedSpeed;
        this.nextSignal = nextSignal;
        this.displayPos = displayPos;
        this.above = above;
    }

    @Override
    protected void write(ByteBuf buffer) {
        ByteBufUtils.writeUTF8String(buffer, signalType.toString());
        buffer.writeBoolean(this.last);
        buffer.writeBoolean(this.repeat);
        buffer.writeBoolean(this.reducedSpeed);
        buffer.writeInt(this.nextSignal.size());
        for (BlockPos pos : this.nextSignal) {
            buffer.writeInt(pos.X);
            buffer.writeInt(pos.Y);
            buffer.writeInt(pos.Z);
        }
        buffer.writeInt(this.displayPos.size());
        for (BlockPos pos : this.displayPos) {
            buffer.writeInt(pos.X);
            buffer.writeInt(pos.Y);
            buffer.writeInt(pos.Z);
        }
        buffer.writeBoolean(this.above);
    }

    @Override
    protected void read(ByteBuf buffer) {
        this.signalType = SignalType.getType(ByteBufUtils.readUTF8String(buffer));
        this.last = buffer.readBoolean();
        this.repeat = buffer.readBoolean();
        this.reducedSpeed = buffer.readBoolean();
        int nextSignalSize = buffer.readInt();
        this.nextSignal = new ArrayList<>();
        for (int i = 0; i < nextSignalSize; i++) {
            int X = buffer.readInt();
            int Y = buffer.readInt();
            int Z = buffer.readInt();
            this.nextSignal.add(new BlockPos(X, Y, Z));
        }
        int displayPosSize = buffer.readInt();
        this.displayPos = new ArrayList<>();
        for (int i = 0; i < displayPosSize; i++) {
            int X = buffer.readInt();
            int Y = buffer.readInt();
            int Z = buffer.readInt();
            this.displayPos.add(new BlockPos(X, Y, Z));
        }
        this.above = buffer.readBoolean();
    }

    //ここ鯖
    @Override
    public IMessage onMessage(PacketSignalController message, MessageContext ctx) {
        // port: 1.7.10 ran this on the network thread; 1.20.4 world access belongs to the server thread
        ServerPlayer player = ctx.getServerHandler().player;
        player.server.execute(() -> {
            Level world = player.level();
            BlockEntity te = message.getTileEntity(world);
            // port: 1.7.10 cast without a check (another / no tile entity there threw and the sender was disconnected);
            // such a packet is ignored instead
            if (!(te instanceof TileEntitySignalController tile)) {
                SignalControllerCore.LOGGER.warn("[SignalController] {} sent settings for ({}, {}, {}), which is no SignalController", player.getGameProfile().getName(), message.x, message.y, message.z);
                return;
            }
            tile.setSignalType(message.signalType);
            tile.setLast(message.last);
            tile.setRepeat(message.repeat);
            tile.setReducedSpeed(message.reducedSpeed);
            tile.setNextSignal(message.nextSignal);
            tile.setDisplayPos(message.displayPos);
            tile.setAbove(message.above);
            tile.sendPacketToClient();
            tile.setChanged();
        });
        return null;
    }
}
