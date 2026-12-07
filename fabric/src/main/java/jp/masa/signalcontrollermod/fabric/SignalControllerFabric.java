package jp.masa.signalcontrollermod.fabric;

import jp.masa.signalcontrollermod.SignalControllerCore;
import net.fabricmc.api.ModInitializer;

/** Fabric "main" entrypoint (after RealTrainMod:Reborn's: fabric.mod.json depends on "rtm") */
public final class SignalControllerFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        SignalControllerCore.register();
        SignalControllerCore.init();
    }
}
