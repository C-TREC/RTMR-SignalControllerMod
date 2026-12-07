package jp.masa.signalcontrollermod.gui;

import jp.masa.signalcontrollermod.SignalControllerCore;
import jp.masa.signalcontrollermod.block.tileentity.TileEntitySignalController;
import tw.com.c_trec.rtmr.compat.gui.IGuiHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class SignalControllerGUIHandler implements IGuiHandler {

    @Override
    public Object getServerGuiElement(int ID, Player player, Level world, int x, int y, int z) {
        return null;
    }

    @Override
    public Object getClientGuiElement(int ID, Player player, Level world, int x, int y, int z) {
        return Client.get(ID, player, x, y, z);
    }

    /** client classes only reached on the client */
    private static final class Client {
        static Object get(int ID, Player player, int x, int y, int z) {
            if (ID == SignalControllerCore.guiId_ATSController) {
                return new GUISignalController((TileEntitySignalController) player.level().getBlockEntity(new BlockPos(x, y, z)));
            }
            return null;
        }
    }
}
