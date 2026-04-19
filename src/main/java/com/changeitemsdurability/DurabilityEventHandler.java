package com.changeitemsdurability;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import org.slf4j.Logger;

import java.lang.reflect.Field;
import java.util.Map;

@EventBusSubscriber(modid = ChangeItemsDurability.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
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

        // In 1.21.1, durability is stored in DataComponents.MAX_DAMAGE on the Item's component map.
        // We need to access the mutable components field via reflection to patch it.
        Field componentsField = getComponentsField();
        if (componentsField == null) {
            LOGGER.error("[ChangeItemsDurability] Could not access components field! Aborting.");
            return;
        }

        int appliedCount = 0;
        int skipped = 0;

        for (Map.Entry<String, Integer> entry : overrides.entrySet()) {
            String itemId = entry.getKey();
            int newDurability = entry.getValue();

            ResourceLocation rl;
            try {
                rl = ResourceLocation.parse(itemId);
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

            // Check the item actually has a MAX_DAMAGE component (i.e. is damageable)
            Integer currentDurability = item.components().get(DataComponents.MAX_DAMAGE);
            if (currentDurability == null) {
                LOGGER.warn("[ChangeItemsDurability] Item '{}' has no MAX_DAMAGE component (not damageable?), skipping.", itemId);
                skipped++;
                continue;
            }

            try {
                // Build a new component map with the patched MAX_DAMAGE value
                net.minecraft.core.component.DataComponentMap original =
                        (net.minecraft.core.component.DataComponentMap) componentsField.get(item);

                net.minecraft.core.component.DataComponentMap patched =
                        net.minecraft.core.component.DataComponentMap.builder()
                                .addAll(original)
                                .set(DataComponents.MAX_DAMAGE, newDurability)
                                .build();

                componentsField.set(item, patched);
                LOGGER.info("[ChangeItemsDurability] {} : {} -> {}", itemId, currentDurability, newDurability);
                appliedCount++;
            } catch (Exception e) {
                LOGGER.error("[ChangeItemsDurability] Failed to patch '{}': {}", itemId, e.getMessage());
                skipped++;
            }
        }

        LOGGER.info("[ChangeItemsDurability] Applied {} overrides ({} skipped).", appliedCount, skipped);
    }

    private static Field getComponentsField() {
        // The field is named 'components' in Item (confirmed from log scan)
        try {
            Field f = Item.class.getDeclaredField("components");
            f.setAccessible(true);
            LOGGER.info("[ChangeItemsDurability] Found components field.");
            return f;
        } catch (NoSuchFieldException e) {
            LOGGER.error("[ChangeItemsDurability] 'components' field not found in Item: {}", e.getMessage());
            return null;
        }
    }
}
