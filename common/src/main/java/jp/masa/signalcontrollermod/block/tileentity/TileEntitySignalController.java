package jp.masa.signalcontrollermod.block.tileentity;

import jp.masa.signalcontrollermod.SignalControllerConfig;
import jp.masa.signalcontrollermod.SignalControllerCore;
import jp.masa.signalcontrollermod.gui.signalcontroller.SignalType;
import jp.masa.signalcontrollermod.utils.BlockPos;
import jp.ngt.rtm.electric.TileEntitySignal;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 1.7.10 TileEntitySignalController (v1.4.0), same NBT keys and the same per-tick signal logic. The "server edition"
 * (伺服器專用版) jar's stepwise rise is an option ({@link SignalControllerConfig#stepwiseRise}, default off).
 */
public class TileEntitySignalController extends TileEntityCustom {
    private SignalType signalType;
    private List<BlockPos> nextSignal;
    private List<BlockPos> displayPos;
    private boolean above;
    private boolean last;
    private boolean repeat;
    private boolean reducedSpeed;
    /** server edition: one level per tick while the target is above the current level */
    private final SignalTransitionTimer riseTimer = new SignalTransitionTimer();
    /** last signal level read per position (null value: no signal there), used while that chunk is still loading */
    private final Map<Long, Integer> signalCache = new HashMap<>();
    /** {@link #getSignalNoWait}: the chunk is still loading and nothing has been read there yet */
    private static final Object NOT_READ_YET = new Object();

    public TileEntitySignalController(net.minecraft.core.BlockPos pos, BlockState state) {
        super(SignalControllerCore.TE_SIGNAL_CONTROLLER, pos, state);
        this.signalType = SignalType.signal3;
        this.nextSignal = new ArrayList<>(Collections.singletonList(new BlockPos(0, 0, 0)));
        this.displayPos = new ArrayList<>(Collections.singletonList(new BlockPos(0, 0, 0)));
        this.above = false;
        this.last = false;
        this.repeat = false;
        this.reducedSpeed = false;
    }

    @Override
    public void updateEntity() {
        Level world = this.level;
        if (!world.isClientSide) {
            int MAXSIGNALLEVEL = 6;
            List<Integer> nextSignalList = new ArrayList<>();
            boolean nextSignalPending = false;

            for (BlockPos pos : this.nextSignal) {
                Object nextSignal = this.getSignalNoWait(world, pos.X, pos.Y, pos.Z);
                if (nextSignal == NOT_READ_YET) nextSignalPending = true;

                if (nextSignal instanceof Integer) {
                    nextSignalList.add((int) nextSignal);
                }
            }
            // a next signal whose chunk is still loading was never read: keep the outputs until it can be read
            if (nextSignalPending) return;
            int nextSignalLevel = (this.last) ? 1 : nextSignalList.stream().mapToInt(v -> v).max().orElse(0);

            // RS入力(停止現示)
            boolean isRSPowered = world.hasNeighborSignal(this.worldPosition); //レッドストーン確認

            //表示する信号機の制御
            //変化したときだけ変更するようにすることで負荷を減らすこと
            int signalLevel = (this.repeat && (3 <= nextSignalLevel && nextSignalLevel <= 4)) ? nextSignalLevel : this.signalType.upSignalLevel(nextSignalLevel);
            if (signalLevel > MAXSIGNALLEVEL) signalLevel = MAXSIGNALLEVEL;
            if (isRSPowered) signalLevel = 1;

            int x = this.worldPosition.getX(), z = this.worldPosition.getZ();
            if (SignalControllerConfig.stepwiseRise) {
                this.updateStepwise(world, x, z, signalLevel);
                return;
            }

            Object currentSignal;
            if (this.above) {
                Integer aboveY = this.searchSignalAboveY(world);
                if (aboveY != null) {
                    currentSignal = getSignalNoWait(world, x, aboveY, z);
                    if (currentSignal instanceof Integer && (int) currentSignal != signalLevel)
                        setSignal(world, x, aboveY, z, signalLevel);
                }
            }

            for (BlockPos pos : this.displayPos) {
                if (!(pos.X == 0 && pos.Y == 0 && pos.Z == 0)) {
                    currentSignal = getSignalNoWait(world, pos.X, pos.Y, pos.Z);
                    if (currentSignal instanceof Integer && (int) currentSignal != signalLevel) {
                        setSignal(world, pos.X, pos.Y, pos.Z, signalLevel);
                    }
                }
            }
        }
    }

    /** the server edition's output step: each output once (above first), falls at once, rises one level per tick */
    private void updateStepwise(Level world, int x, int z, int signalLevel) {
        Map<String, int[]> outputs = new LinkedHashMap<>();
        if (this.above) {
            Integer aboveY = this.searchSignalAboveY(world);
            if (aboveY != null) {
                this.addSignalOutput(outputs, world, x, aboveY, z);
            }
        }
        for (BlockPos pos : this.displayPos) {
            if (!(pos.X == 0 && pos.Y == 0 && pos.Z == 0)) {
                this.addSignalOutput(outputs, world, pos.X, pos.Y, pos.Z);
            }
        }
        boolean rising = false;
        for (int[] o : outputs.values()) {
            if (SignalTransition.isRising(o[3], signalLevel)) {
                rising = true;
                break;
            }
        }
        boolean riseStepDue = this.riseTimer.tick(rising);
        for (int[] o : outputs.values()) {
            int next = SignalTransition.nextLevel(o[3], signalLevel, riseStepDue);
            if (o[3] != next) {
                this.setSignal(world, o[0], o[1], o[2], next);
            }
        }
    }

    private void addSignalOutput(Map<String, int[]> outputs, Level world, int x, int y, int z) {
        String key = x + "," + y + "," + z;
        if (outputs.containsKey(key)) return;
        Object level = this.getSignalNoWait(world, x, y, z);
        if (level instanceof Integer) {
            outputs.put(key, new int[]{x, y, z, (Integer) level});
        }
    }

    private static volatile Field signalLevelField;

    /** 1.7.10 NGTUtil.getField(TileEntitySignal.class, tile, "signalLevel") (the server edition caches the field) */
    private Object getSignal(Level world, int x, int y, int z) {
        BlockEntity tileEntity = world.getBlockEntity(new net.minecraft.core.BlockPos(x, y, z));
        if (tileEntity instanceof TileEntitySignal) {
            try {
                Field f = signalLevelField;
                if (f == null) {
                    f = TileEntitySignal.class.getDeclaredField("signalLevel");
                    f.setAccessible(true);
                    signalLevelField = f;
                }
                return f.get(tileEntity);
            } catch (ReflectiveOperationException e) {
                e.printStackTrace();
                return null;
            }
        }
        return null;
    }

    /**
     * {@link #getSignal} without making the server thread wait: hasChunk is already true while a chunk is still
     * loading, and getBlockEntity would then block until it has loaded. While the chunk is not loaded this returns the
     * last value read there ({@link #NOT_READ_YET} if none) and requests the chunk.
     */
    private Object getSignalNoWait(Level world, int x, int y, int z) {
        if (world.isOutsideBuildHeight(y)) return null; // getBlockEntity's answer, no chunk involved
        long key = net.minecraft.core.BlockPos.asLong(x, y, z);
        if (!isChunkLoaded(world, x, z)) {
            return this.signalCache.containsKey(key) ? this.signalCache.get(key) : NOT_READ_YET;
        }
        Object level = this.getSignal(world, x, y, z);
        this.signalCache.put(key, level instanceof Integer ? (Integer) level : null);
        return level;
    }

    /**
     * whether the chunk at x, z is loaded. Adds the 1-tick ticket the blocking read added on each tick (so the chunk
     * loads and stays loaded as before), but does not wait for the chunk to load.
     */
    private static boolean isChunkLoaded(Level world, int x, int z) {
        ServerChunkCache chunkSource = (ServerChunkCache) world.getChunkSource();
        ChunkPos chunkPos = new ChunkPos(x >> 4, z >> 4);
        chunkSource.addRegionTicket(TicketType.UNKNOWN, chunkPos, 0, chunkPos);
        return chunkSource.getChunkNow(chunkPos.x, chunkPos.z) != null;
    }

    private void setSignal(Level world, int x, int y, int z, int level) {
        // still loading: written on a later tick (the read before this one keeps seeing the old level)
        if (!world.isOutsideBuildHeight(y) && !isChunkLoaded(world, x, z)) return;
        BlockEntity tileEntity = world.getBlockEntity(new net.minecraft.core.BlockPos(x, y, z));
        if (tileEntity instanceof TileEntitySignal) {
            ((TileEntitySignal) tileEntity).setElectricity(x, y, z, level);
        }
    }

    /**
     * the first RTM signal 1..32 blocks above, or null (0 is a valid height, the world goes below it)
     */
    private Integer searchSignalAboveY(Level world) {
        int searchMaxCount = 32;

        for (int i = 1; i <= searchMaxCount; i++) {
            int y = this.worldPosition.getY() + i;
            BlockEntity tileEntity = world.getBlockEntity(new net.minecraft.core.BlockPos(this.worldPosition.getX(), y, this.worldPosition.getZ()));
            if (tileEntity instanceof TileEntitySignal) return y;
        }
        return null;
    }

    @Override
    public void readFromNBT(CompoundTag nbt) {
        this.signalType = SignalType.getType(nbt.getString("signalType"));
        this.last = nbt.getBoolean("last");
        this.repeat = nbt.getBoolean("repeat");
        this.reducedSpeed = nbt.getBoolean("reducedSpeed");
        this.nextSignal.clear();
        this.displayPos.clear();
        if (nbt.contains("nextSignalList") && nbt.contains("displayPosList")) {
            // nextSignal
            ListTag nextSignalList = nbt.getList("nextSignalList", Tag.TAG_COMPOUND);
            for (int i = 0; i < nextSignalList.size(); i++) {
                CompoundTag tag = nextSignalList.getCompound(i);
                this.nextSignal.add(BlockPos.readFromNBT(tag));
            }
            // displayPos
            ListTag displayPosList = nbt.getList("displayPosList", Tag.TAG_COMPOUND);
            for (int i = 0; i < displayPosList.size(); i++) {
                CompoundTag tag = displayPosList.getCompound(i);
                this.displayPos.add(BlockPos.readFromNBT(tag));
            }
        } else {
            int nextSignalSize = nbt.getInt("nextSignalSize");
            if (nextSignalSize != 0) {
                for (int i = 0; i < nextSignalSize; i++) {
                    this.nextSignal.add(BlockPos.fromIntArray(this.getIntArray(nbt, "nextSignal" + i)));
                }
            }
            // displayPos
            int displayPosSize = nbt.getInt("displayPosSize");
            if (displayPosSize != 0) {
                for (int i = 0; i < displayPosSize; i++) {
                    this.displayPos.add(BlockPos.fromIntArray(this.getIntArray(nbt, "displayPos" + i)));
                }
            }
        }
        this.above = nbt.getBoolean("above");
    }

    @Override
    public void writeToNBT(CompoundTag nbt) {
        nbt.putString("signalType", this.signalType.toString());
        nbt.putBoolean("last", this.last);
        nbt.putBoolean("repeat", this.repeat);
        nbt.putBoolean("reducedSpeed", this.reducedSpeed);
        // nextSignal
        ListTag nextSignalList = new ListTag();
        this.nextSignal.forEach(blockPos -> nextSignalList.add(BlockPos.writeToNBT(blockPos)));
        nbt.put("nextSignalList", nextSignalList);

        // displayPos
        ListTag displayPosList = new ListTag();
        this.displayPos.forEach(blockPos -> displayPosList.add(BlockPos.writeToNBT(blockPos)));
        nbt.put("displayPosList", displayPosList);

        nbt.putBoolean("above", this.above);
    }

    private int[] getIntArray(CompoundTag nbt, String key) {
        int[] intArray = nbt.getIntArray(key);
        return intArray.length == 0 ? new int[3] : intArray;
    }

    public SignalType getSignalType() {
        return (this.signalType == null) ? this.signalType = SignalType.signal3 : this.signalType;
    }

    public void setSignalType(SignalType signalType) {
        this.signalType = signalType;
    }

    public List<BlockPos> getNextSignal() {
        return nextSignal;
    }

    public void setNextSignal(List<BlockPos> nextSignal) {
        this.nextSignal = nextSignal;
    }

    public boolean addNextSignal(BlockPos nextSignalPos) {
        BlockPos pos000 = new BlockPos(0, 0, 0);
        for (BlockPos pos : this.nextSignal) {
            if (pos.equals(nextSignalPos)) {
                return false;
            } else if (pos.equals(new BlockPos(0, 0, 0))) {
                pos000 = pos;
            }
        }
        this.nextSignal.remove(pos000);
        this.nextSignal.add(nextSignalPos);
        return true;
    }

    public List<BlockPos> getDisplayPos() {
        return displayPos;
    }

    public void setDisplayPos(List<BlockPos> displayPos) {
        this.displayPos = displayPos;
    }

    public boolean addDisplayPos(BlockPos displayPos) {
        BlockPos pos000 = new BlockPos(0, 0, 0);
        for (BlockPos pos : this.displayPos) {
            if (pos.equals(displayPos)) {
                return false;
            } else if (pos.equals(new BlockPos(0, 0, 0))) {
                pos000 = pos;
            }
        }
        this.displayPos.remove(pos000);
        this.displayPos.add(displayPos);
        return true;
    }

    public boolean isLast() {
        return last;
    }

    public void setLast(boolean last) {
        this.last = last;
    }

    public boolean isRepeat() {
        return repeat;
    }

    public void setRepeat(boolean repeat) {
        this.repeat = repeat;
    }

    public boolean isReducedSpeed() {
        return reducedSpeed;
    }

    public void setReducedSpeed(boolean reducedSpeed) {
        this.reducedSpeed = reducedSpeed;
    }

    public boolean isAbove() {
        return above;
    }

    public void setAbove(boolean above) {
        this.above = above;
    }
}
