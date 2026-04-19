package com.changeitemsdurability;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import org.slf4j.Logger;

import java.lang.reflect.Field;
import java.util.Map;

@Mod.EventBusSubscriber(modid = ChangeItemsDurability.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class DurabilityEventHandler {

    private static final Logger LOGGER = ChangeItemsDurability.LOGGER;

    @SubscribeEvent
    public static void onLoadComplete(FMLLoadCompleteEvent event) {
        DurabilityConfig.load();
        applyDurabilityOverrides();
    }

    private static void applyDurabilityOverrides() {
        Map<String, Integer> overrides = DurabilityConfig.getDurabilityMap();

        if (overrides.isEmpty()) {
            LOGGER.info("[ChangeItemsDurability] No durability overrides configured.");
            return;
        }

        Field maxDamageField = findMaxDamageField();
        if (maxDamageField == null) {
            LOGGER.error("[ChangeItemsDurability] Could not find maxDamage field! Aborting.");
            return;
        }

        int appliedCount = 0;
        int skipped = 0;

        for (Map.Entry<String, Integer> entry : overrides.entrySet()) {
            String itemId = entry.getKey();
            int newDurability = entry.getValue();

            ResourceLocation rl;
            try {
                rl = new ResourceLocation(itemId);
            } catch (Exception e) {
                LOGGER.warn("[ChangeItemsDurability] Invalid item id '{}', skipping.", itemId);
                skipped++;
                continue;
            }

            if (!BuiltInRegistries.ITEM.containsKey(rl)) {
                LOGGER.warn("[ChangeItemsDurability] Item '{}' not found in registry, skipping.", itemId);
                skipped++;
                continue;
            }

            Item item = BuiltInRegistries.ITEM.get(rl);

            try {
                int oldDurability = maxDamageField.getInt(item);
                maxDamageField.setInt(item, newDurability);
                LOGGER.info("[ChangeItemsDurability] {} : {} -> {}", itemId, oldDurability, newDurability);
                appliedCount++;
            } catch (Exception e) {
                LOGGER.error("[ChangeItemsDurability] Failed to set durability for '{}': {}", itemId, e.getMessage());
                skipped++;
            }
        }

        LOGGER.info("[ChangeItemsDurability] Applied {} overrides ({} skipped).", appliedCount, skipped);
    }

    private static Field findMaxDamageField() {
        // Log all fields so we can diagnose if it fails again
        LOGGER.info("[ChangeItemsDurability] Scanning Item fields:");
        for (Field f : Item.class.getDeclaredFields()) {
            LOGGER.info("[ChangeItemsDurability]   {} ({})", f.getName(), f.getType().getSimpleName());
        }

        // Diamond sword has 1561 durability by default - use it to identify the correct field
        Item diamondSword = BuiltInRegistries.ITEM.get(new ResourceLocation("minecraft:diamond_sword"));

        for (Field f : Item.class.getDeclaredFields()) {
            if (f.getType() != int.class) continue;
            f.setAccessible(true);
            try {
                int val = f.getInt(diamondSword);
                LOGGER.info("[ChangeItemsDurability]   int field '{}' = {}", f.getName(), val);
                if (val == 1561) {
                    LOGGER.info("[ChangeItemsDurability] Found maxDamage field: '{}'", f.getName());
                    return f;
                }
            } catch (Exception e) {
                LOGGER.warn("[ChangeItemsDurability]   Could not read field '{}'", f.getName());
            }
        }

        LOGGER.error("[ChangeItemsDurability] No int field with value 1561 found in Item.");
        return null;
    }
}
