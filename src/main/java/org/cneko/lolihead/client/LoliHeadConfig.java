package org.cneko.lolihead.client;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;

@Config(name = "loli_head")
public class LoliHeadConfig implements ConfigData {
    public boolean enable = true;
    @ConfigEntry.Gui.Tooltip
    public boolean enable_when_scale_more_than_1 = false;
    @ConfigEntry.Gui.CollapsibleObject
    public Algorithm algorithm = new Algorithm();
    @ConfigEntry.Gui.CollapsibleObject
    public CustomScale custom_head_scale = new CustomScale();
    public static class CustomScale {
        public float xScale = 1f;
        public float yScale = 1f;
        public float zScale = 1f;
    }
    public static class Algorithm {
        @ConfigEntry.Gui.Tooltip
        public boolean enable = true;
        @ConfigEntry.Gui.Tooltip
        public boolean modify_head_scale = true;
        @ConfigEntry.Gui.Tooltip
        public float ratio = 1f;
    }

    public static LoliHeadConfig getConfig(){
        return AutoConfig.getConfigHolder(LoliHeadConfig.class).getConfig();
    }
}
