package com.changeitemsdurability;

import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(ChangeItemsDurability.MOD_ID)
public class ChangeItemsDurability {

    public static final String MOD_ID = "changeitemsdurability";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ChangeItemsDurability() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        modEventBus.addListener(this::commonSetup);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("[ChangeItemsDurability] Mod initialized.");
    }
}
