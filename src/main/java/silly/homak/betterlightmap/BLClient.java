package silly.homak.betterlightmap;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.Toml4jConfigSerializer;
import net.fabricmc.api.ClientModInitializer;
import silly.homak.betterlightmap.config.LightmapConfig;

public class BLClient implements ClientModInitializer {
    public static final String MOD_ID = "betterlightmap";
    @Override
    public void onInitializeClient() {
        AutoConfig.register(LightmapConfig.class, Toml4jConfigSerializer::new);
    }
}
