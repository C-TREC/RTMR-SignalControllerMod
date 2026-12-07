package jp.masa.signalcontrollermod.fabric;

import jp.masa.signalcontrollermod.SignalControllerClient;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/** Fabric "client" entrypoint */
@Environment(EnvType.CLIENT)
public final class SignalControllerFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        SignalControllerClient.init();
    }
}
