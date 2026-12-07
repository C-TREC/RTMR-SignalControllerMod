package jp.masa.signalcontrollermod.forge;

import jp.masa.signalcontrollermod.SignalControllerClient;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** Forge client glue: the Fabric "client" entrypoint's work in FMLClientSetupEvent (main thread, items registered) */
@OnlyIn(Dist.CLIENT)
final class SignalControllerForgeClient {
    private SignalControllerForgeClient() {
    }

    static void construct(IEventBus bus) {
        bus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(SignalControllerClient::init));
    }
}
