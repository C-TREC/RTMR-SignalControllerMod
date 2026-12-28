package jp.masa.signalcontrollermod.compat;

import dev.architectury.event.events.common.LifecycleEvent;
import dev.architectury.event.events.common.TickEvent;
import jp.masa.signalcontrollermod.SignalControllerCore;
import jp.ngt.ngtlib.item.ItemUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.storage.LevelResource;
import tw.com.c_trec.rtmr.compat.world.convert.LegacyPlaceholderStore;
import tw.com.c_trec.rtmr.compat.world.convert.LegacyPlaceholders;
import tw.com.c_trec.rtmr.compat.world.convert.LegacyWorld;
import tw.com.c_trec.rtmr.platform.event.ServerChunkEvents;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Set;

/**
 * Restores SignalControllerMod content of old worlds that RealTrainMod:Reborn's world converter kept as placeholders,
 * through RTMR's restore API ({@code tw.com.c_trec.rtmr.compat.world.convert.LegacyRestore}):
 * <ul>
 *   <li>blocks: {@link LegacyPlaceholderStore} entries named {@code SignalControllerMod:ATSController} (1.7.10) /
 *       {@code signalcontrollermod:signalcontroller} (1.12.2) (a Java block restorer: RTMR calls it when their chunk
 *       loads and for {@code /rtm legacy restore}, and archives the entry) become SignalController blocks again, the
 *       tile entity loaded from the original NBT (same keys);</li>
 *   <li>items: {@code rtm:legacy_placeholder} stacks ({@code Legacy = {Name, Meta, Tag}}) of the block / the pos setting
 *       tool (an item restorer: RTMR applies it in player inventories, containers, item frames, dropped items, ender
 *       chests);</li>
 *   <li>the older converter format (an {@code rtm:legacy_placeholder} block entity with {@code Legacy = {Name, Meta,
 *       Source, TileEntity}}), which RTMR restores only for its own content: here, when chunks of a converted world load.</li>
 * </ul>
 */
public final class LegacyRestore {
    public static final Set<String> BLOCK_NAMES = Set.of("SignalControllerMod:ATSController", "signalcontrollermod:signalcontroller");
    public static final Set<String> TOOL_NAMES = Set.of("SignalControllerMod:ItemPosSettingTool", "signalcontrollermod:itempossettingtool");

    private static final Deque<Object[]> QUEUE = new ArrayDeque<>();
    /** the world was converted (RTMR's record) or has a placeholder store: old placeholder block entities may exist */
    private static boolean legacyWorld;
    public static int restoredBlocks, restoredItems;

    private LegacyRestore() {
    }

    public static void init() {
        tw.com.c_trec.rtmr.compat.world.convert.LegacyRestore.registerBlockRestorer(BLOCK_NAMES, (level, e) -> {
            restore(level, e.pos(), e.name(), e.tileEntity());
            return true;
        });
        tw.com.c_trec.rtmr.compat.world.convert.LegacyRestore.registerItemRestorer(LegacyRestore::restoreStack);

        // the older format: placeholder block entities in the chunks of a converted world
        LifecycleEvent.SERVER_BEFORE_START.register(server -> {
            Path root = server.getWorldPath(LevelResource.ROOT);
            boolean legacy;
            try {
                legacy = LegacyWorld.forRoot(root).isLegacy();
            } catch (RuntimeException e) {
                legacy = false;
            }
            legacyWorld = legacy || Files.isDirectory(root.resolve(LegacyPlaceholderStore.DIR));
        });
        LifecycleEvent.SERVER_STOPPED.register(server -> {
            synchronized (QUEUE) {
                QUEUE.clear();
            }
            legacyWorld = false;
        });
        ServerChunkEvents.CHUNK_LOAD.register((level, chunk) -> {
            if (legacyWorld) {
                synchronized (QUEUE) {
                    QUEUE.add(new Object[]{level.dimension(), chunk.getPos()});
                }
            }
        });
        TickEvent.SERVER_POST.register(LegacyRestore::tick);
    }

    private static void tick(MinecraftServer server) {
        long end = System.nanoTime() + 20_000_000L;
        while (System.nanoTime() < end) {
            Object[] job;
            synchronized (QUEUE) {
                job = QUEUE.poll();
            }
            if (job == null) break;
            @SuppressWarnings("unchecked")
            ServerLevel level = server.getLevel((ResourceKey<Level>) job[0]);
            ChunkPos cp = (ChunkPos) job[1];
            // getChunkNow, not hasChunk: hasChunk is already true while the chunk is still loading, and getChunk then
            // made the server thread wait for it; a chunk that becomes loaded again queues its job again
            if (level == null || level.getChunkSource().getChunkNow(cp.x, cp.z) == null) continue;
            try {
                restoreChunkNow(level, cp);
            } catch (RuntimeException t) {
                SignalControllerCore.LOGGER.error("[SignalController] restoring old-world blocks of chunk {} failed", cp, t);
            }
        }
    }

    /** restores the older-format placeholder block entities of a chunk now */
    public static void restoreChunkNow(ServerLevel level, ChunkPos cp) {
        LevelChunk chunk = level.getChunk(cp.x, cp.z);
        List<BlockEntity> tiles = new ArrayList<>(chunk.getBlockEntities().values());
        for (BlockEntity be : tiles) {
            if (!(be instanceof LegacyPlaceholders.TileEntityLegacyPlaceholder p)) continue;
            CompoundTag legacy = p.getLegacyData();
            String name = legacy.getString("Name");
            if (!BLOCK_NAMES.contains(name)) continue;
            restore(level, be.getBlockPos(), name, legacy.contains("TileEntity", Tag.TAG_COMPOUND) ? legacy.getCompound("TileEntity") : null);
        }
    }

    private static void restore(ServerLevel level, BlockPos pos, String name, CompoundTag te) {
        level.removeBlockEntity(pos);
        level.setBlock(pos, SignalControllerCore.blockATSController.defaultBlockState(), Block.UPDATE_CLIENTS);
        BlockEntity be = level.getBlockEntity(pos);
        if (be != null && te != null) {
            be.load(te.copy());
            be.setChanged();
        }
        restoredBlocks++;
        if (restoredBlocks <= 10 || restoredBlocks % 100 == 0) {
            SignalControllerCore.LOGGER.info("[SignalController] restored old-world {} at {} ({} so far)", name, pos, restoredBlocks);
        }
    }

    /** a SignalControllerMod item for a placeholder stack, or null (RTMR's item restorer) */
    public static ItemStack restoreStack(ItemStack stack) {
        if (stack.isEmpty() || !stack.hasTag() || !stack.is(LegacyPlaceholders.ITEM)) return null;
        CompoundTag legacy = stack.getTag().getCompound("Legacy");
        String name = legacy.getString("Name");
        ItemStack out;
        if (BLOCK_NAMES.contains(name)) {
            out = new ItemStack(SignalControllerCore.itemATSController, stack.getCount());
        } else if (TOOL_NAMES.contains(name)) {
            out = ItemUtil.create(SignalControllerCore.itemPosSettingTool, stack.getCount(), legacy.getInt("Meta"));
        } else {
            return null;
        }
        if (legacy.contains("Tag", Tag.TAG_COMPOUND)) {
            CompoundTag tag = legacy.getCompound("Tag").copy();
            if (out.hasTag()) tag.merge(out.getTag());
            out.setTag(tag);
        }
        restoredItems++;
        SignalControllerCore.LOGGER.info("[SignalController] restored old-world item {}", out);
        return out;
    }
}
