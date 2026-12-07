package jp.masa.signalcontrollermod.block;

import jp.masa.signalcontrollermod.SignalControllerCore;
import jp.masa.signalcontrollermod.block.tileentity.TileEntityCustom;
import jp.masa.signalcontrollermod.block.tileentity.TileEntitySignalController;
import tw.com.c_trec.rtmr.compat.gui.LegacyGuiHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;

/**
 * 1.7.10 BlockContainer(Material.rock), no hardness set (= 0, breaks at once), stone sound. Material.rock needs a
 * tool for drops (a pickaxe; by hand nothing drops), as in 1.7.10.
 */
public class SignalController extends BaseEntityBlock {
    public SignalController() {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops()
                .strength(0.0F, 0.0F)
                .sound(SoundType.STONE));
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    /** "SignalControllerBlock" (1.7.10 unlocalized name tile.SignalControllerMod:SignalController) */
    @Override
    public String getDescriptionId() {
        return "tile.SignalControllerMod:SignalController.name";
    }

    @Override
    public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        //ブロックを右クリックした際の動作
        LegacyGuiHandler.openGui(player, SignalControllerCore.MODID, SignalControllerCore.guiId_ATSController, player.level(), pos.getX(), pos.getY(), pos.getZ());
        return InteractionResult.sidedSuccess(world.isClientSide);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntitySignalController(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        // 1.7.10 updateEntity ran on both sides but only acted on the server
        return level.isClientSide ? null : (l, p, s, be) -> {
            if (be instanceof TileEntityCustom te) {
                te.updateEntity();
            }
        };
    }
}
