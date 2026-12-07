package jp.masa.signalcontrollermod.item;

import jp.masa.signalcontrollermod.block.tileentity.TileEntitySignalController;
import jp.masa.signalcontrollermod.utils.BlockPos;
import jp.ngt.ngtlib.io.NGTLog;
import jp.ngt.ngtlib.item.ItemUtil;
import jp.ngt.rtm.electric.TileEntitySignal;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * 1.7.10 ItemPosSettingTool: damage 0 = NextSignal, 1 = DisplayPos (1.20.4: the stack's "Damage" value, as the RTM
 * port keeps item metadata). Right click an RTM signal: remember its position; right click a SignalController
 * (sneaking, otherwise the block opens its GUI first, as 1.7.10): add it.
 */
public class ItemPosSettingTool extends Item {
    public ItemPosSettingTool() {
        super(new Item.Properties());
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level world = ctx.getLevel();
        Player player = ctx.getPlayer();
        ItemStack itemStack = ctx.getItemInHand();
        int x = ctx.getClickedPos().getX(), y = ctx.getClickedPos().getY(), z = ctx.getClickedPos().getZ();
        if (!world.isClientSide && player != null) {
            BlockEntity tileEntity = world.getBlockEntity(ctx.getClickedPos());
            if (tileEntity instanceof TileEntitySignal) {
                if (!itemStack.hasTag()) {
                    itemStack.setTag(new CompoundTag());
                }
                itemStack.getTag().putIntArray("pos", new int[]{x, y, z});
                NGTLog.sendChatMessage(player, String.format("Position saved!(%s, %s ,%s)", x, y, z));
            } else if (tileEntity instanceof TileEntitySignalController) {
                if (itemStack.hasTag()) {
                    CompoundTag tag = itemStack.getTag();
                    int[] pos = tag.getIntArray("pos");
                    // port: 1.7.10 read pos[0..2] unchecked (a tagged tool without "pos" threw); nothing happens instead
                    if (pos.length < 3) {
                        return InteractionResult.PASS;
                    }
                    int damage = ItemUtil.getMetadata(itemStack);
                    if (damage == 0) {
                        boolean added = ((TileEntitySignalController) tileEntity).addNextSignal(new BlockPos(pos[0], pos[1], pos[2]));
                        if (added) {
                            NGTLog.sendChatMessage(player, String.format("NextSignal added (%s, %s ,%s)!", pos[0], pos[1], pos[2]));
                        } else {
                            NGTLog.sendChatMessage(player, "NextSignal already added");
                        }
                    } else if (damage == 1) {
                        boolean added = ((TileEntitySignalController) tileEntity).addDisplayPos(new BlockPos(pos[0], pos[1], pos[2]));
                        if (added) {
                            NGTLog.sendChatMessage(player, String.format("DisplayPos added (%s, %s ,%s)!", pos[0], pos[1], pos[2]));
                        } else {
                            NGTLog.sendChatMessage(player, "DisplayPos already added");
                        }
                    }
                    ((TileEntitySignalController) tileEntity).sendPacketToClient();
                    // port: 1.7.10 did not mark the chunk modified here (the change could be lost on unload); saved now
                    tileEntity.setChanged();
                }
            }
        }
        return InteractionResult.PASS;
    }

    /** item.SignalControllerMod:ItemPosSettingTool.<damage>.name */
    @Override
    public String getDescriptionId(ItemStack itemStack) {
        return "item.SignalControllerMod:ItemPosSettingTool." + ItemUtil.getMetadata(itemStack) + ".name";
    }
}
