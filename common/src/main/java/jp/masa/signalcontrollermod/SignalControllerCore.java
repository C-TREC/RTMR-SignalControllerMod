package jp.masa.signalcontrollermod;

import dev.architectury.registry.CreativeTabRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import jp.masa.signalcontrollermod.block.SignalController;
import jp.masa.signalcontrollermod.block.tileentity.TileEntitySignalController;
import jp.masa.signalcontrollermod.compat.LegacyRestore;
import jp.masa.signalcontrollermod.gui.SignalControllerGUIHandler;
import jp.masa.signalcontrollermod.item.ItemPosSettingTool;
import jp.masa.signalcontrollermod.network.PacketSignalController;
import jp.ngt.ngtlib.item.ItemUtil;
import net.fabricmc.api.EnvType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import tw.com.c_trec.rtmr.compat.gui.LegacyGuiHandler;
import tw.com.c_trec.rtmr.compat.net.SimpleNetworkWrapper;

/**
 * 1.7.10 {@code @Mod(modid = "SignalControllerMod")}, run by the loader glue (Fabric "main" entrypoint
 * {@code jp.masa.signalcontrollermod.fabric.SignalControllerFabric}; Forge {@code jp.masa.signalcontrollermod.forge.SignalControllerForge}):
 * {@link #register()} = 1.7.10 preInit (block / items / block entity / tab through Architectury DeferredRegister: at
 * once on Fabric, in Forge's RegisterEvents on Forge, as RealTrainMod:Reborn's add-ons do), {@link #init()} = init
 * (config, GUI handler, network, old-world restore). Registry names follow masa300's 1.12.2 version: block / item
 * signalcontrollermod:signalcontroller, item signalcontrollermod:itempossettingtool, block entity
 * signalcontrollermod:te_signalcontroller. 1.7.10 names (SignalControllerMod:ATSController,
 * SignalControllerMod:ItemPosSettingTool, tile entity TE_SignalController) are mapped by {@link LegacyRestore}.
 */
public final class SignalControllerCore {
    /** the 1.7.10 mod id: network channel, GUI handler key */
    public static final String MODID = "SignalControllerMod";
    /** the Fabric / Forge mod id and registry namespace */
    public static final String DOMAIN = "signalcontrollermod";
    public static final String VERSION = "1.4.0";

    public static final Logger LOGGER = LogManager.getLogger("SignalControllerMod");

    public static final int guiId_ATSController = 0;

    public static final SimpleNetworkWrapper NETWORK_WRAPPER = new SimpleNetworkWrapper(MODID);

    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(DOMAIN, Registries.BLOCK);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(DOMAIN, Registries.ITEM);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(DOMAIN, Registries.BLOCK_ENTITY_TYPE);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(DOMAIN, Registries.CREATIVE_MODE_TAB);

    // set when registered (Forge: in its RegisterEvent; blocks before items / block entities / tabs)
    public static Block blockATSController;
    public static Item itemATSController;
    public static Item itemPosSettingTool;
    public static BlockEntityType<TileEntitySignalController> TE_SIGNAL_CONTROLLER;
    public static CreativeModeTab tabUtils;

    private SignalControllerCore() {
    }

    /** preInit: Block / Item登録 (Forge: from the mod constructor, the mod bus known to Architectury) */
    public static void register() {
        BLOCKS.register("signalcontroller", () -> blockATSController = new SignalController());
        ITEMS.register("signalcontroller", () -> itemATSController = new BlockItem(blockATSController, new Item.Properties()));
        ITEMS.register("itempossettingtool", () -> itemPosSettingTool = new ItemPosSettingTool());
        BLOCK_ENTITIES.register("te_signalcontroller", () -> TE_SIGNAL_CONTROLLER =
                BlockEntityType.Builder.of(TileEntitySignalController::new, blockATSController).build(null));
        // 1.7.10 tab "SignalController": the block, then the tool damage 0 and 1 (getSubItems)
        TABS.register("signalcontroller", () -> tabUtils = CreativeTabRegistry.create(builder -> builder
                .title(Component.literal("SignalController"))
                .icon(() -> new ItemStack(itemATSController))
                .displayItems((params, output) -> {
                    output.accept(itemATSController);
                    output.accept(ItemUtil.create(itemPosSettingTool, 1, 0));
                    output.accept(ItemUtil.create(itemPosSettingTool, 1, 1));
                })));
        BLOCKS.register();
        ITEMS.register();
        BLOCK_ENTITIES.register();
        TABS.register();
    }

    /** init (Forge: FMLConstructModEvent work on the main thread, after RealTrainMod:Reborn's init) */
    public static void init() {
        SignalControllerConfig.load();
        LegacyGuiHandler.registerGuiHandler(MODID, new SignalControllerGUIHandler());
        NETWORK_WRAPPER.registerMessage(PacketSignalController.class, PacketSignalController.class, 0, EnvType.SERVER);

        // old worlds converted by RealTrainMod:Reborn: SignalControllers kept as placeholders are restored
        LegacyRestore.init();

    }
}
