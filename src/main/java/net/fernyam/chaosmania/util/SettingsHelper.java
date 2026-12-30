package net.fernyam.chaosmania.util;

import net.fernyam.chaosmania.data.settings.ClientSettingsManager;
import net.fernyam.chaosmania.data.settings.custom.client.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class SettingsHelper {

    // ==================== БЛОКИ ====================

    public static void toggleBlockInList(String uuid, Block block) {
        if (block == null || uuid == null) return;
        String id = BuiltInRegistries.BLOCK.getKey(block).toString();

        BlockSettings settings = ClientSettingsManager.getBlockSettings(uuid);
        if (settings == null) return;

        if (settings.isBlockExists(id)) {
            settings.removeBlock(id);
        } else {
            settings.addBlock(id);
        }
        ClientSettingsManager.saveBlockSettings(uuid);
    }

    public static void toggleBlockPlace(String uuid, String blockId) {
        BlockSettings settings = ClientSettingsManager.getBlockSettings(uuid);
        if (settings == null) return;
        settings.toggleBlockPlace(blockId);
        ClientSettingsManager.saveBlockSettings(uuid);
    }

    public static void toggleBlockBreak(String uuid, String blockId) {
        BlockSettings settings = ClientSettingsManager.getBlockSettings(uuid);
        if (settings == null) return;
        settings.toggleBlockBreak(blockId);
        ClientSettingsManager.saveBlockSettings(uuid);
    }

    public static void toggleBlockRightClick(String uuid, String blockId) {
        BlockSettings settings = ClientSettingsManager.getBlockSettings(uuid);
        if (settings == null) return;
        settings.toggleBlockRightClick(blockId);
        ClientSettingsManager.saveBlockSettings(uuid);
    }

    public static void toggleBlockLeftClick(String uuid, String blockId) {
        BlockSettings settings = ClientSettingsManager.getBlockSettings(uuid);
        if (settings == null) return;
        settings.toggleBlockLeftClick(blockId);
        ClientSettingsManager.saveBlockSettings(uuid);
    }

    public static void toggleBlockPlaceControl(String uuid) {
        BlockSettings settings = ClientSettingsManager.getBlockSettings(uuid);
        if (settings == null) return;
        settings.toggleGlobalPlaceBlock();
        ClientSettingsManager.saveBlockSettings(uuid);
    }

    public static void toggleBlockBreakControl(String uuid) {
        BlockSettings settings = ClientSettingsManager.getBlockSettings(uuid);
        if (settings == null) return;
        settings.toggleGlobalBreakBlock();
        ClientSettingsManager.saveBlockSettings(uuid);
    }

    public static void toggleBlockRightClickControl(String uuid) {
        BlockSettings settings = ClientSettingsManager.getBlockSettings(uuid);
        if (settings == null) return;
        settings.toggleGlobalRightClickBlock();
        ClientSettingsManager.saveBlockSettings(uuid);
    }

    public static void toggleBlockLeftClickControl(String uuid) {
        BlockSettings settings = ClientSettingsManager.getBlockSettings(uuid);
        if (settings == null) return;
        settings.toggleGlobalLeftClickBlock();
        ClientSettingsManager.saveBlockSettings(uuid);
    }

    public static boolean canPlaceBlock(String uuid, String blockId) {
        BlockSettings settings = ClientSettingsManager.getBlockSettings(uuid);
        return settings != null && settings.canPlaceBlock(blockId);
    }

    public static boolean canBreakBlock(String uuid, String blockId) {
        BlockSettings settings = ClientSettingsManager.getBlockSettings(uuid);
        return settings != null && settings.canBreakBlock(blockId);
    }

    public static boolean canRightClickBlock(String uuid, String blockId) {
        BlockSettings settings = ClientSettingsManager.getBlockSettings(uuid);
        return settings != null && settings.canRightClickBlock(blockId);
    }

    public static boolean canLeftClickBlock(String uuid, String blockId) {
        BlockSettings settings = ClientSettingsManager.getBlockSettings(uuid);
        return settings != null && settings.canLeftClickBlock(blockId);
    }

    // ==================== ПРЕДМЕТЫ ====================

    public static void toggleItemInList(String uuid, Item item) {
        if (item == null || uuid == null) return;
        String id = BuiltInRegistries.ITEM.getKey(item).toString();

        ItemSettings settings = ClientSettingsManager.getItemSettings(uuid);
        if (settings == null) return;

        if (settings.isItemExists(id)) {
            settings.removeItem(id);
        } else {
            settings.addItem(id);
        }
        ClientSettingsManager.saveItemSettings(uuid);
    }

    public static void toggleItemDrop(String uuid, String itemId) {
        ItemSettings settings = ClientSettingsManager.getItemSettings(uuid);
        if (settings == null) return;
        settings.toggleItemDrop(itemId);
        ClientSettingsManager.saveItemSettings(uuid);
    }

    public static void toggleItemPickup(String uuid, String itemId) {
        ItemSettings settings = ClientSettingsManager.getItemSettings(uuid);
        if (settings == null) return;
        settings.toggleItemPickup(itemId);
        ClientSettingsManager.saveItemSettings(uuid);
    }

    public static void toggleItemDropControl(String uuid) {
        ItemSettings settings = ClientSettingsManager.getItemSettings(uuid);
        if (settings == null) return;
        settings.toggleGlobalDropItem();
        ClientSettingsManager.saveItemSettings(uuid);
    }

    public static void toggleItemPickupControl(String uuid) {
        ItemSettings settings = ClientSettingsManager.getItemSettings(uuid);
        if (settings == null) return;
        settings.toggleGlobalPickupItem();
        ClientSettingsManager.saveItemSettings(uuid);
    }

    public static boolean canDropItem(String uuid, String itemId) {
        ItemSettings settings = ClientSettingsManager.getItemSettings(uuid);
        return settings != null && settings.canDropItem(itemId);
    }

    public static boolean canPickupItem(String uuid, String itemId) {
        ItemSettings settings = ClientSettingsManager.getItemSettings(uuid);
        return settings != null && settings.canPickupItem(itemId);
    }

    // ==================== СЕМЕНА ====================

    public static void toggleSeedInList(String uuid, Item seed) {
        if (seed == null || uuid == null) return;
        String id = BuiltInRegistries.ITEM.getKey(seed).toString();

        SeedSettings settings = ClientSettingsManager.getSeedSettings(uuid);
        if (settings == null) return;

        if (settings.isSeedExists(id)) {
            settings.removeSeed(id);
        } else {
            settings.addSeed(id);
        }
        ClientSettingsManager.saveSeedSettings(uuid);
    }

    public static void toggleSeedPlanting(String uuid, String seedId) {
        SeedSettings settings = ClientSettingsManager.getSeedSettings(uuid);
        if (settings == null) return;
        settings.toggleSeedPlant(seedId);
        ClientSettingsManager.saveSeedSettings(uuid);
    }

    public static void toggleSeedPlantControl(String uuid) {
        SeedSettings settings = ClientSettingsManager.getSeedSettings(uuid);
        if (settings == null) return;
        settings.toggleGlobalPlantSeed();
        ClientSettingsManager.saveSeedSettings(uuid);
    }

    public static boolean canPlantSeed(String uuid, String seedId) {
        SeedSettings settings = ClientSettingsManager.getSeedSettings(uuid);
        return settings != null && settings.canPlantSeed(seedId);
    }

    // ==================== ЖИТЕЛИ ====================

    public static void toggleVillagerInList(String uuid, String professionId) {
        if (professionId == null || uuid == null) return;

        VillagerSettings settings = ClientSettingsManager.getVillagerSettings(uuid);
        if (settings == null) return;

        if (settings.isProfessionExists(professionId)) {
            settings.removeProfession(professionId);
        } else {
            settings.addProfession(professionId);
        }
        ClientSettingsManager.saveVillagerSettings(uuid);
    }

    public static void toggleVillagerTrade(String uuid, String professionId) {
        VillagerSettings settings = ClientSettingsManager.getVillagerSettings(uuid);
        if (settings == null) return;
        settings.toggleProfessionTrade(professionId);
        ClientSettingsManager.saveVillagerSettings(uuid);
    }

    public static void toggleVillagerTradeControl(String uuid) {
        VillagerSettings settings = ClientSettingsManager.getVillagerSettings(uuid);
        if (settings == null) return;
        settings.toggleGlobalTradeVillager();
        ClientSettingsManager.saveVillagerSettings(uuid);
    }

    public static void toggleWanderingTraderControl(String uuid) {
        VillagerSettings settings = ClientSettingsManager.getVillagerSettings(uuid);
        if (settings == null) return;
        settings.toggleGlobalTradeWanderingTrader();
        ClientSettingsManager.saveVillagerSettings(uuid);
    }

    public static boolean canTradeWithVillager(String uuid, String professionId) {
        VillagerSettings settings = ClientSettingsManager.getVillagerSettings(uuid);
        return settings != null && settings.canTradeWithVillager(professionId);
    }

    public static boolean canTradeWithWanderingTrader(String uuid) {
        VillagerSettings settings = ClientSettingsManager.getVillagerSettings(uuid);
        return settings != null && settings.canTradeWithWanderingTrader();
    }

    // ==================== ЖИВОТНЫЕ ====================

    public static void toggleMobInList(String uuid, EntityType<?> entityType) {
        if (entityType == null || uuid == null) return;
        String id = BuiltInRegistries.ENTITY_TYPE.getKey(entityType).toString();

        MobSettings settings = ClientSettingsManager.getMobSettings(uuid);
        if (settings == null) return;

        if (settings.isMobExists(id)) {
            settings.removeMob(id);
        } else {
            settings.addMob(id);
        }
        ClientSettingsManager.saveMobSettings(uuid);
    }

    public static void toggleMobRightClick(String uuid, String animalId) {
        MobSettings settings = ClientSettingsManager.getMobSettings(uuid);
        if (settings == null) return;
        settings.toggleMobRightClick(animalId);
        ClientSettingsManager.saveMobSettings(uuid);
    }

    public static void toggleMobLeftClick(String uuid, String animalId) {
        MobSettings settings = ClientSettingsManager.getMobSettings(uuid);
        if (settings == null) return;
        settings.toggleMobLeftClick(animalId);
        ClientSettingsManager.saveMobSettings(uuid);
    }

    public static void toggleMobRightClickControl(String uuid) {
        MobSettings settings = ClientSettingsManager.getMobSettings(uuid);
        if (settings == null) return;
        settings.toggleGlobalRightClick();
        ClientSettingsManager.saveMobSettings(uuid);
    }

    public static void toggleMobLeftClickControl(String uuid) {
        MobSettings settings = ClientSettingsManager.getMobSettings(uuid);
        if (settings == null) return;
        settings.toggleGlobalLeftClick();
        ClientSettingsManager.saveMobSettings(uuid);
    }

    public static boolean canRightClickMob(String uuid, String animalId) {
        MobSettings settings = ClientSettingsManager.getMobSettings(uuid);
        return settings != null && settings.canRightClickMob(animalId);
    }

    public static boolean canLeftClickMob(String uuid, String animalId) {
        MobSettings settings = ClientSettingsManager.getMobSettings(uuid);
        return settings != null && settings.canLeftClickMob(animalId);
    }

    // ==================== МОДЫ ====================

    public static void toggleModInList(String uuid, String modId) {
        if (modId == null || uuid == null) return;

        ModSettings settings = ClientSettingsManager.getModSettings(uuid);
        if (settings == null) return;

        if (settings.isModExists(modId)) {
            settings.removeMod(modId);
        } else {
            settings.addMod(modId);
        }
        ClientSettingsManager.saveModSettings(uuid);
    }

    public static void toggleModLoad(String uuid, String modId) {
        ModSettings settings = ClientSettingsManager.getModSettings(uuid);
        if (settings == null) return;
        settings.toggleModLoad(modId);
        ClientSettingsManager.saveModSettings(uuid);
    }

    public static void toggleModLoadControl(String uuid) {
        ModSettings settings = ClientSettingsManager.getModSettings(uuid);
        if (settings == null) return;
        settings.toggleGlobalLoadMod();
        ClientSettingsManager.saveModSettings(uuid);
    }

    public static boolean canLoadMod(String uuid, String modId) {
        ModSettings settings = ClientSettingsManager.getModSettings(uuid);
        return settings != null && settings.canLoadMod(modId);
    }
}