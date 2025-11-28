package silly.homak.betterlightmap.config;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;

@Config(name = "betterlightmap")
public class LightmapConfig implements ConfigData {
    @ConfigEntry.Gui.Tooltip
    public boolean enabled = true;

    @ConfigEntry.Gui.CollapsibleObject
    public ColorConfig colors = new ColorConfig();

    public static class ColorConfig {
        @ConfigEntry.ColorPicker
        @ConfigEntry.Gui.Tooltip
        public int brightColor = 0xFFEFAB;

        @ConfigEntry.BoundedDiscrete(max = 100, min = 0)
        @ConfigEntry.Gui.Tooltip
        public int brightStrength = 25;

        @ConfigEntry.ColorPicker
        @ConfigEntry.Gui.Tooltip
        public int darkColor = 0x7A82FF;

        @ConfigEntry.BoundedDiscrete(max = 100, min = 0)
        @ConfigEntry.Gui.Tooltip
        public int darkStrength = 50;
    }
}