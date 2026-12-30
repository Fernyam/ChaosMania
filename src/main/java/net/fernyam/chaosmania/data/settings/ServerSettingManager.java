//package net.fernyam.chaosmania.data.settings;
//
//import com.google.gson.reflect.TypeToken;
//import net.fernyam.chaosmania.ChaosManiaMod;
//import net.fernyam.chaosmania.data.settings.base.BaseClientSettings;
//import net.fernyam.chaosmania.data.settings.base.BaseServerSettings;
//import net.fernyam.chaosmania.data.settings.base.BaseSettingManager;
//import net.fernyam.chaosmania.data.settings.custom.client.*;
//import net.fernyam.chaosmania.data.settings.custom.server.TagSettings;
//import net.neoforged.fml.loading.FMLPaths;
//
//import java.io.FileWriter;
//import java.io.IOException;
//import java.lang.reflect.Type;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//public class ServerSettingManager extends BaseSettingManager
//{
//    private static final Path CONFIG_SERVER_DIR = FMLPaths.GAMEDIR.get().resolve(
//            String.format("config/%s/server", ChaosManiaMod.MOD_ID)
//    );
//
//    private static final Map<String, TagSettings> tagCache = new HashMap<>();
//
//    private static final Path TAG_PATH = CONFIG_SERVER_DIR.resolve("tag.json");
//
//    public static void loadCache()
//    {
//        lock.writeLock().lock();
//        try {
//            if (cacheLoaded) return;
//
//            tagCache.clear();
//
//            if (!Files.exists(CONFIG_SERVER_DIR)) {
//                createDefaultConfig();
//            }
//
//            loadSettings(BLOCKS_PATH, blockCache, new TypeToken<List<BlockSettings>>() {}.getType());
//            loadSettings(ITEMS_PATH, itemCache, new TypeToken<List<ItemSettings>>() {}.getType());
//            loadSettings(SEEDS_PATH, seedCache, new TypeToken<List<SeedSettings>>() {}.getType());
//            loadSettings(VILLAGERS_PATH, villagerCache, new TypeToken<List<VillagerSettings>>() {}.getType());
//            loadSettings(MOBS_PATH, mobCache, new TypeToken<List<MobSettings>>() {}.getType());
//            loadSettings(MODS_PATH, modCache, new TypeToken<List<ModSettings>>() {}.getType());
//
//            ensureGlobalSettings();
//
//            cacheLoaded = true;
//            LOGGER.info("Loaded all settings");
//
//        } catch (Exception e) {
//            LOGGER.error("Failed to load config files!", e);
//            createDefaultConfig();
//            cacheLoaded = true;
//        } finally {
//            lock.writeLock().unlock();
//        }
//    }
//
//    public static void createDefaultConfig() {
//        try {
//            if (Files.notExists(CONFIG_SERVER_DIR)) {
//                Files.createDirectories(CONFIG_SERVER_DIR);
//            }
//
//            saveAllSettings();
//
//            LOGGER.info("Created default config at: {}", CONFIG_SERVER_DIR);
//        } catch (IOException e) {
//            LOGGER.error("Failed to create default config!", e);
//        }
//    }
//
//    private static void saveAllSettings() {
//
//        saveSettings(TAG_PATH , tagCache);
//    }
//
//    private static <T extends BaseServerSettings> void saveSettings(Path file, Map<String, T> cache) {
//        try {
//            if (Files.notExists(CONFIG_SERVER_DIR)) {
//                Files.createDirectories(CONFIG_SERVER_DIR);
//            }
//
//            List<T> list = new ArrayList<>(cache.values());
//            try (FileWriter writer = new FileWriter(file.toFile())) {
//                GSON.toJson(list, writer);
//            }
//        } catch (IOException e) {
//            LOGGER.error("Failed to save: {}", file, e);
//        }
//    }
//
//    private static <T extends BaseServerSettings> void loadSettings(Path file, Map<String, T> cache, Type type) {
//        if (!Files.exists(file)) return;
//
//        try {
//            String json = Files.readString(file);
//            List<T> list = GSON.fromJson(json, type);
//
//            if (list != null) {
//                for (T settings : list) {
//                    cache.put(settings.getUuidPlayer(), settings);
//                }
//            }
//        } catch (IOException e) {
//            LOGGER.error("Failed to load: {}", file, e);
//        }
//    }
//}
