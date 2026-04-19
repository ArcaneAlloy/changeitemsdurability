package com.changeitemsdurability;

import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles reading the changeitemsdurability.conf file.
 *
 * Format (compatible with original Forge mod):
 *
 *   items {
 *       "modid:item_name"=123
 *       ...
 *   }
 */
public class DurabilityConfig {

    private static final Logger LOGGER = ChangeItemsDurability.LOGGER;

    private static final Map<String, Integer> DURABILITY_MAP = new HashMap<>();
    private static final String CONFIG_FILE_NAME = "changeitemsdurability.conf";

    public static Map<String, Integer> getDurabilityMap() {
        return DURABILITY_MAP;
    }

    public static void load() {
        Path configFile = FMLPaths.CONFIGDIR.get().resolve(CONFIG_FILE_NAME);

        LOGGER.info("[ChangeItemsDurability] Config path: {}", configFile);

        if (!Files.exists(configFile)) {
            createDefaultConfig(configFile);
            LOGGER.info("[ChangeItemsDurability] Created default config at: {}", configFile);
            return;
        }

        parseConfFile(configFile);
        LOGGER.info("[ChangeItemsDurability] Loaded {} durability overrides.", DURABILITY_MAP.size());
    }

    private static void createDefaultConfig(Path path) {
        String defaultContent = """
                items {
                    # Format: "modid:item_name"=durability
                    # Examples:
                    # "minecraft:diamond_sword"=750
                    # "minecraft:netherite_sword"=1250
                    # "minecraft:trident"=325
                }
                """;
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, defaultContent);
        } catch (IOException e) {
            LOGGER.error("[ChangeItemsDurability] Failed to create default config: {}", e.getMessage(), e);
        }
    }

    private static void parseConfFile(Path path) {
        DURABILITY_MAP.clear();

        List<String> lines;
        try {
            lines = Files.readAllLines(path);
        } catch (IOException e) {
            LOGGER.error("[ChangeItemsDurability] Failed to read config file: {}", e.getMessage(), e);
            return;
        }

        boolean insideItems = false;

        for (String raw : lines) {
            String line = raw.trim();

            if (line.isEmpty() || line.startsWith("#")) continue;

            if (line.toLowerCase().replace(" ", "").startsWith("items{")) {
                insideItems = true;
                continue;
            }

            if (line.equals("}")) {
                insideItems = false;
                continue;
            }

            if (!insideItems) continue;

            int eqIndex = line.lastIndexOf('=');
            if (eqIndex < 0) continue;

            String keyPart = line.substring(0, eqIndex).trim();
            String valuePart = line.substring(eqIndex + 1).trim();

            // Strip surrounding quotes from key
            if (keyPart.startsWith("\"") && keyPart.endsWith("\"")) {
                keyPart = keyPart.substring(1, keyPart.length() - 1);
            }

            try {
                int durability = Integer.parseInt(valuePart);
                if (durability <= 0) {
                    LOGGER.warn("[ChangeItemsDurability] Skipping invalid durability ({}) for: {}", durability, keyPart);
                    continue;
                }
                DURABILITY_MAP.put(keyPart, durability);
                LOGGER.debug("[ChangeItemsDurability] Registered: {} -> {}", keyPart, durability);
            } catch (NumberFormatException e) {
                LOGGER.warn("[ChangeItemsDurability] Could not parse value '{}' for item '{}'", valuePart, keyPart);
            }
        }
    }
}
