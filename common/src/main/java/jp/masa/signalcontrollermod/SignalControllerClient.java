package jp.masa.signalcontrollermod;

import dev.architectury.registry.item.ItemPropertiesRegistry;
import jp.ngt.ngtlib.item.ItemUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.ResourceLocation;

/** client init, run by the loader glue after {@link SignalControllerCore#init()}, the items registered (Fabric "client" entrypoint / Forge FMLClientSetupEvent) */
@Environment(EnvType.CLIENT)
public final class SignalControllerClient {
    private SignalControllerClient() {
    }

    public static void init() {
        // 1.7.10 getIconFromDamage: Pos_Setting_Tool0 / Pos_Setting_Tool1 (item model override on "meta")
        ItemPropertiesRegistry.register(SignalControllerCore.itemPosSettingTool, new ResourceLocation(SignalControllerCore.DOMAIN, "meta"),
                (stack, level, entity, seed) -> ItemUtil.getMetadata(stack));
    }
}
