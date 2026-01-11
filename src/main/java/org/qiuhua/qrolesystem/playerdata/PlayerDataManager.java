package org.qiuhua.qrolesystem.playerdata;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.qiuhua.qrolesystem.Main;
import org.qiuhua.qrolesystem.database.DatabaseManager;
import org.qiuhua.qrolesystem.database.RoleDataCache;
import org.qiuhua.qrolesystem.hook.AttributeHook;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerDataManager {


    public static final ConcurrentHashMap<UUID, PlayerData> allPlayerData = new ConcurrentHashMap<>();


    public static PlayerData getPlayerData(UUID uuid) {
        if(Bukkit.getPlayer(uuid) == null) {
            return null;
        }
        if(!allPlayerData.containsKey(uuid)) {
            Player player = Bukkit.getPlayer(uuid);
            PlayerData playerData = new PlayerData(player);
            allPlayerData.put(uuid, playerData);
        }
        return allPlayerData.get(uuid);
    }

    public static PlayerData getPlayerData(Player player) {
        UUID uuid = player.getUniqueId();
        if(!allPlayerData.containsKey(uuid)) {
            PlayerData playerData = new PlayerData(player);
            allPlayerData.put(uuid, playerData);
        }
        return allPlayerData.get(uuid);
    }

    /**
     * 移除玩家数据 并且保存且清理属性
     * @param player
     */
    public static void removePlayerData(Player player) {
        UUID uuid = player.getUniqueId();
        if(allPlayerData.containsKey(uuid)) {
            PlayerData playerData = allPlayerData.get(uuid);
            playerData.getScheduledTask().cancel();
            playerData.clearAsyncTasks();

            Map<String, RoleDataCache> map = PlayerDataManager.getRoleDataCache(uuid);
            List<String> useList = new ArrayList<>();
            playerData.getUseRoleDataList().forEach(roleData -> {
                useList.add(roleData.getRoleId());
            });
            DatabaseManager.savePlayerActiveRoles(uuid, useList);
            DatabaseManager.saveAllPlayerRoles(uuid, map);

            allPlayerData.remove(uuid);
        }
    }

    /**
     * 移除玩家数据 并且保存且清理属性
     * @param uuid
     */
    public static void removePlayerData(UUID uuid) {
        if(allPlayerData.containsKey(uuid)) {
            PlayerData playerData = allPlayerData.get(uuid);
            playerData.getScheduledTask().cancel();
            playerData.clearAsyncTasks();

            Map<String, RoleDataCache> map = PlayerDataManager.getRoleDataCache(uuid);
            List<String> useList = new ArrayList<>();
            playerData.getUseRoleDataList().forEach(roleData -> {
                useList.add(roleData.getRoleId());
            });
            DatabaseManager.savePlayerActiveRoles(uuid, useList);
            DatabaseManager.saveAllPlayerRoles(uuid, map);

            allPlayerData.remove(uuid);
        }
    }

    /**
     * 获取玩家的全部角色 RoleDataCache
     * @param uuid
     * @return
     */
    public static Map<String, RoleDataCache> getRoleDataCache(UUID uuid){
        PlayerData playerData = allPlayerData.get(uuid);
        Map<String, RoleDataCache> map = new HashMap<>();
        playerData.getRoleDataMap().forEach(((roleId, roleData) -> {
            //测试模式的角色不保存
            if(roleData.getTestModel()) return;
            RoleDataCache roleDataCache = new RoleDataCache(roleData);
            map.put(roleId, roleDataCache);
        }));
        return map;
    }

    /**
     * 在数据库加载玩家的全部角色数据
     * @param uuid
     */
    public static void loadPlayerRoleData(UUID uuid){
        PlayerData playerData = allPlayerData.get(uuid);
        Map<String, RoleDataCache> roleDataCacheMap = DatabaseManager.loadPlayerRolesByIds(uuid, new ArrayList<>(playerData.getRoleDataMap().keySet()));
        playerData.getRoleDataMap().forEach(((roleId, roleData) -> {
            RoleDataCache roleDataCache = roleDataCacheMap.get(roleId);
            if(roleDataCache != null){
                roleDataCache.recoverRoleData(roleData);
                roleData.updateAttributesInfo();
                Main.log("从数据库中加载 " + roleId);
            }
        }));
        List<String> useList = DatabaseManager.loadPlayerActiveRoles(uuid);

        Bukkit.getScheduler().runTask(Main.plugin, ()->{
            useList.forEach(playerData::addUseRole);
        });


    }



}
