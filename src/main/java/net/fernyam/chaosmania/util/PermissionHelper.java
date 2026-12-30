package net.fernyam.chaosmania.util;

import net.fernyam.chaosmania.data.settings.*;
import net.fernyam.chaosmania.data.settings.custom.client.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class PermissionHelper {

    private static BlockSettings getGlobalBlock() {
        return ClientSettingsManager.getBlockSettings(ClientSettingsManager.ALL_PLAYER_UUID);
    }

    private static ItemSettings getGlobalItem() {
        return ClientSettingsManager.getItemSettings(ClientSettingsManager.ALL_PLAYER_UUID);
    }

    private static SeedSettings getGlobalSeed() {
        return ClientSettingsManager.getSeedSettings(ClientSettingsManager.ALL_PLAYER_UUID);
    }

    private static VillagerSettings getGlobalVillager() {
        return ClientSettingsManager.getVillagerSettings(ClientSettingsManager.ALL_PLAYER_UUID);
    }

    private static MobSettings getGlobalMob() {
        return ClientSettingsManager.getMobSettings(ClientSettingsManager.ALL_PLAYER_UUID);
    }

    private static BlockSettings getPlayerBlock(Player player) {
        return ClientSettingsManager.getBlockSettings(player.getUUID().toString());
    }

    private static ItemSettings getPlayerItem(Player player) {
        return ClientSettingsManager.getItemSettings(player.getUUID().toString());
    }

    private static SeedSettings getPlayerSeed(Player player) {
        return ClientSettingsManager.getSeedSettings(player.getUUID().toString());
    }

    private static VillagerSettings getPlayerVillager(Player player) {
        return ClientSettingsManager.getVillagerSettings(player.getUUID().toString());
    }

    private static MobSettings getPlayerMob(Player player) {
        return ClientSettingsManager.getMobSettings(player.getUUID().toString());
    }

    // ==================== Блоки ====================

    public static boolean canPlaceBlock(Player player, Block block) {
        if (player == null || block == null) return true;

        BlockSettings personal = getPlayerBlock(player);
        BlockSettings global = getGlobalBlock();
        String blockId = BuiltInRegistries.BLOCK.getKey(block).toString();

        if (personal != null && personal.isBlockPlaceControlEnabled()) {
            if (personal.isBlockExists(blockId)) {
                return personal.canPlaceBlock(blockId);
            }
        }

        if (global != null && global.isBlockPlaceControlEnabled()) {
            if (global.isBlockExists(blockId)) {
                return global.canPlaceBlock(blockId);
            }
        }

        return true;
    }

    public static boolean canBreakBlock(Player player, Block block) {
        if (player == null || block == null) return true;

        BlockSettings personal = getPlayerBlock(player);
        BlockSettings global = getGlobalBlock();
        String blockId = BuiltInRegistries.BLOCK.getKey(block).toString();

        if (personal != null && personal.isBlockBreakControlEnabled()) {
            if (personal.isBlockExists(blockId)) {
                return personal.canBreakBlock(blockId);
            }
        }

        if (global != null && global.isBlockBreakControlEnabled()) {
            if (global.isBlockExists(blockId)) {
                return global.canBreakBlock(blockId);
            }
        }

        return true;
    }

    public static boolean canRightClickBlock(Player player , Block block)
    {
        BlockSettings personal = getPlayerBlock(player);
        BlockSettings global = getGlobalBlock();
        String blockId = BuiltInRegistries.BLOCK.getKey(block).toString();

        if (personal != null && personal.isBlockRightClickControlEnabled()) {
            if (personal.isBlockExists(blockId)) {
                return personal.canRightClickBlock(blockId);
            }
        }

        if (global != null && global.isBlockRightClickControlEnabled()) {
            if (global.isBlockExists(blockId)) {
                return global.canRightClickBlock(blockId);
            }
        }

        return true;
    }

    public static boolean canLeftClickBlock(Player player , Block block)
    {
        BlockSettings personal = getPlayerBlock(player);
        BlockSettings global = getGlobalBlock();
        String blockId = BuiltInRegistries.BLOCK.getKey(block).toString();

        if (personal != null && personal.isBlockLeftClickControlEnabled()) {
            if (personal.isBlockExists(blockId)) {
                return personal.canLeftClickBlock(blockId);
            }
        }

        if (global != null && global.isBlockLeftClickControlEnabled()) {
            if (global.isBlockExists(blockId)) {
                return global.canLeftClickBlock(blockId);
            }
        }

        return true;
    }

    // ==================== Предметы ====================

    public static boolean canDropItem(Player player, Item item) {
        if (player == null || item == null) return true;

        ItemSettings personal = getPlayerItem(player);
        ItemSettings global = getGlobalItem();
        String itemId = BuiltInRegistries.ITEM.getKey(item).toString();

        if (personal != null && personal.isItemDropControlEnabled()) {
            if (personal.isItemExists(itemId)) {
                return personal.canDropItem(itemId);
            }
        }

        if (global != null && global.isItemDropControlEnabled()) {
            if (global.isItemExists(itemId)) {
                return global.canDropItem(itemId);
            }
        }

        return true;
    }

    public static boolean canPickupItem(Player player, Item item) {
        if (player == null || item == null) return true;

        ItemSettings personal = getPlayerItem(player);
        ItemSettings global = getGlobalItem();
        String itemId = BuiltInRegistries.ITEM.getKey(item).toString();

        if (personal != null && personal.isItemPickupControlEnabled()) {
            if (personal.isItemExists(itemId)) {
                return personal.canPickupItem(itemId);
            }
        }

        if (global != null && global.isItemPickupControlEnabled()) {
            if (global.isItemExists(itemId)) {
                return global.canPickupItem(itemId);
            }
        }

        return true;
    }

    // ==================== Семена ====================

    public static boolean canPlantSeed(Player player, Item seed) {
        if (player == null || seed == null) return true;

        SeedSettings personal = getPlayerSeed(player);
        SeedSettings global = getGlobalSeed();
        String seedId = BuiltInRegistries.ITEM.getKey(seed).toString();

        if (personal != null && personal.isSeedPlantControlEnabled()) {
            if (personal.isSeedExists(seedId)) {
                return personal.canPlantSeed(seedId);
            }
        }

        if (global != null && global.isSeedPlantControlEnabled()) {
            if (global.isSeedExists(seedId)) {
                return global.canPlantSeed(seedId);
            }
        }

        return true;
    }

    // ==================== Жители ====================

    public static boolean canTradeWithVillager(Player player, VillagerProfession profession) {
        if (player == null || profession == null) return true;

        VillagerSettings personal = getPlayerVillager(player);
        VillagerSettings global = getGlobalVillager();
        String professionId = BuiltInRegistries.VILLAGER_PROFESSION.getKey(profession).toString();

        if (personal != null && personal.isVillagerTradeControlEnabled()) {
            if (personal.isProfessionExists(professionId)) {
                return personal.canTradeWithVillager(professionId);
            }
        }

        if (global != null && global.isVillagerTradeControlEnabled()) {
            if (global.isProfessionExists(professionId)) {
                return global.canTradeWithVillager(professionId);
            }
        }

        return true;
    }

    public static boolean canTradeWithWanderingTrader(Player player) {
        if (player == null) return true;

        VillagerSettings personal = getPlayerVillager(player);
        VillagerSettings global = getGlobalVillager();

        if (personal != null && personal.isWanderingTraderControlEnabled()) {
            return false;
        }

        if (global != null && global.isWanderingTraderControlEnabled()) {
            return false;
        }

        return true;
    }

    // ==================== Животные ====================

    public static boolean canRightClickMob(Player player, EntityType<?> entityType) {
        if (player == null || entityType == null) return true;

        MobSettings personal = getPlayerMob(player);
        MobSettings global = getGlobalMob();
        String animalId = BuiltInRegistries.ENTITY_TYPE.getKey(entityType).toString();

        if (personal != null && personal.isMobRightClickControlEnabled()) {
            if (personal.isMobExists(animalId)) {
                return personal.canRightClickMob(animalId);
            }
        }

        if (global != null && global.isMobRightClickControlEnabled()) {
            if (global.isMobExists(animalId)) {
                return global.canRightClickMob(animalId);
            }
        }

        return true;
    }

    public static boolean canLeftClickMob(Player player, EntityType<?> entityType) {
        if (player == null || entityType == null) return true;

        MobSettings personal = getPlayerMob(player);
        MobSettings global = getGlobalMob();
        String animalId = BuiltInRegistries.ENTITY_TYPE.getKey(entityType).toString();

        if (personal != null && personal.isMobLeftClickControlEnabled()) {
            if (personal.isMobExists(animalId)) {
                return personal.canLeftClickMob(animalId);
            }
        }

        if (global != null && global.isMobLeftClickControlEnabled()) {
            if (global.isMobExists(animalId)) {
                return global.canLeftClickMob(animalId);
            }
        }

        return true;
    }
}