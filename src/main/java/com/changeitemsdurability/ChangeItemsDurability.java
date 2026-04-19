package com.changeitemsdurability;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;

@Mod(ChangeItemsDurability.MOD_ID)
public class ChangeItemsDurability {

    public static final String MOD_ID = "changeitemsdurability";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ChangeItemsDurability(IEventBus modEventBus) {
        modEventBus.addListener(this::commonSetup);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("[ChangeItemsDurability] Mod initialized.");
    }
}
