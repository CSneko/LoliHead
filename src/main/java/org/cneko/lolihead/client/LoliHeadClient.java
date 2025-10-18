package org.cneko.lolihead.client;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.JanksonConfigSerializer;
import net.fabricmc.api.ClientModInitializer;

public class LoliHeadClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        AutoConfig.register(LoliHeadConfig.class, JanksonConfigSerializer::new);
    }
}
