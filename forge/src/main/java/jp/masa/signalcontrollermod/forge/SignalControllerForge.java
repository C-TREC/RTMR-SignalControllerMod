package jp.masa.signalcontrollermod.forge;

import dev.architectury.platform.forge.EventBuses;
import jp.masa.signalcontrollermod.SignalControllerCore;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLConstructModEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * Forge mod "signalcontrollermod", the same init as the Fabric entrypoints (jp.masa.signalcontrollermod.fabric), set up
 * as RealTrainMod:Reborn's add-ons do: the constructor (an FML worker thread) wires the mod bus and hands the registry
 * entries to Architectury (DeferredRegister: made and registered in Forge's RegisterEvents); the init (the Fabric main /
 * client entrypoints' work) runs as FMLConstructModEvent work on the main thread, after every mod is constructed and
 * after RTMR's init (mods.toml ordering AFTER rtm).
 */
@Mod(SignalControllerCore.DOMAIN)
public final class SignalControllerForge {
    public SignalControllerForge() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        // Architectury needs the mod bus before any of its registries / events are used
        EventBuses.registerModEventBus(SignalControllerCore.DOMAIN, bus);
        SignalControllerCore.register();
        // client init (item model property of the registered tool): FMLClientSetupEvent, the registries filled
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> SignalControllerForgeClient.construct(bus));
        bus.addListener((FMLConstructModEvent e) -> e.enqueueWork(() -> {
            try {
                SignalControllerCore.init();
            } catch (Throwable t) {
                SignalControllerCore.LOGGER.error("[SignalController] init failed", t);
                throw t;
            }
        }));
    }
}
