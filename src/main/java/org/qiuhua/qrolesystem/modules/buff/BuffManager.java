package org.qiuhua.qrolesystem.modules.buff;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.qiuhua.qrolesystem.Main;
import org.qiuhua.qrolesystem.api.event.RoleBuffAddEvents;
import org.qiuhua.qrolesystem.api.event.RoleBuffRemoveEvents;
import org.qiuhua.qrolesystem.hook.AttributeHook;
import org.qiuhua.qrolesystem.modules.role.RoleData;
import org.qiuhua.qrolesystem.playerdata.PlayerData;
import org.qiuhua.qrolesystem.playerdata.PlayerDataManager;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class BuffManager {

    /**
     * 固定每0.25秒执行一次的任务 用来处理buff数据
     */
    @Getter
    public static BukkitTask scheduledTask;

    public static final ConcurrentHashMap<LivingEntity, EntityBuff> entityBuffList = new ConcurrentHashMap<>();


    /**
     * 获取当前的buff 如果不填角色则只检查自身 填了角色则会检查改角色和自身
     * @param player
     * @param buffId
     * @param roleId
     * @return
     */
    public static BuffData getBuffData(Player player, String buffId, String roleId) {
        PlayerData playerData = PlayerDataManager.getPlayerData(player);
        BuffData buffData = playerData.getGlobalBuffList().get(buffId);
        if(buffData != null){
            return buffData;
        }
        if(roleId == null){
            buffData = playerData.getUseRoleData().getBuffList().get(buffId);
            if(buffData != null) return buffData;
        }
        if(roleId != null){
            RoleData roleData = playerData.getRoleDataMap().get(roleId);
            if(roleData == null) return null;
            buffData = roleData.getBuffList().get(buffId);
            return buffData;
        }
        return null;
    }



    /**
     * 获取非玩家实体的buff
     * @param livingEntity
     * @param buffId
     * @return
     */
    public static BuffData getBuffData(LivingEntity livingEntity, String buffId) {
        EntityBuff entityBuff = entityBuffList.get(livingEntity);
        if(entityBuff != null) {
            return entityBuff.getGlobalBuffList().get(buffId);
        }
        return null;
    }





    public static void init() {
        if (scheduledTask == null || scheduledTask.isCancelled()) {
            scheduledTask = Bukkit.getScheduler().runTaskTimerAsynchronously(
                    Main.plugin,
                    BuffManager::scheduledTask,
                    5L, 5L
            );
        }
    }

    /**
     * 添加一个buff
     */
    public static void addBuff(LivingEntity livingEntity, String buffId, BuffData buffData) {
        if (livingEntity instanceof Player) return;

        RoleBuffAddEvents roleBuffAddEvents = new RoleBuffAddEvents(livingEntity, null, buffData);
        Bukkit.getPluginManager().callEvent(roleBuffAddEvents);
        if (roleBuffAddEvents.isCancelled()) return;

        if (!entityBuffList.containsKey(livingEntity)) {
            entityBuffList.put(livingEntity, new EntityBuff());
        }
        EntityBuff entityBuff = entityBuffList.get(livingEntity);

        //直接覆盖buff
        entityBuff.getGlobalBuffList().put(buffId, buffData);
        if(!buffData.getBuffAttribute().isEmpty()){
            //立即更新属性
            AttributeHook.attribute.addLoreAttribute(livingEntity, buffData.getBuffAttribute(), "RoleSystem_GlobalBuff_" + buffId);
            AttributeHook.attribute.update(livingEntity);
        }

        Main.log("添加实体buff " + buffId);
    }


    /**
     * 给玩家添加一个buff
     *
     * @param player
     * @param buffId
     * @param buffData
     */
    public static void addBuff(Player player, String buffId, BuffData buffData) {
        PlayerData playerData = PlayerDataManager.getPlayerData(player);
        RoleBuffAddEvents roleBuffAddEvents = new RoleBuffAddEvents(player, null, buffData);
        Bukkit.getPluginManager().callEvent(roleBuffAddEvents);
        if (roleBuffAddEvents.isCancelled()) return;

        //直接覆盖buff
        playerData.getGlobalBuffList().put(buffId, buffData);
        if(!buffData.getBuffAttribute().isEmpty()){
            //立即更新属性
            AttributeHook.attribute.addLoreAttribute(player, buffData.getBuffAttribute(), "RoleSystem_GlobalBuff_" + buffId);
            AttributeHook.attribute.update(player);
        }


        Main.log("添加玩家全局buff " + buffId);
    }

    /**
     * 给玩家的指定角色添加一个buff
     *
     * @param player
     * @param buffId
     * @param buffData
     * @param roleId
     */
    public static void addBuff(Player player, String buffId, BuffData buffData, String roleId) {
        PlayerData playerData = PlayerDataManager.getPlayerData(player);
        RoleData roleData;
        if(roleId == null){
            roleData = playerData.getUseRoleData();
        }else {
            roleData = playerData.getRoleDataMap().get(roleId);
        }
        if (roleData == null) return;
        RoleBuffAddEvents roleBuffAddEvents = new RoleBuffAddEvents(player, roleData, buffData);
        Bukkit.getPluginManager().callEvent(roleBuffAddEvents);
        if (roleBuffAddEvents.isCancelled()) return;

        //直接覆盖buff
        roleData.getBuffList().put(buffId, buffData);
        //只有当玩家使用的角色是对应的时候 才会立即更新他
        if (playerData.getUseRoleData() != null && playerData.getUseRoleData().getRoleId().equalsIgnoreCase(roleId)) {
            if(!buffData.getBuffAttribute().isEmpty()){
                //立即更新属性
                AttributeHook.attribute.addLoreAttribute(player, buffData.getBuffAttribute(), "RoleSystem_RoleBuff_" + buffId);
                AttributeHook.attribute.update(player);
            }

        }

        Main.log("添加玩家 " + roleId + " buff " + buffId);
    }

    /**
     * 移除一个buff
     *
     * @param livingEntity
     * @param buffId
     */
    public static void removeBuff(LivingEntity livingEntity, String buffId) {
        if (livingEntity instanceof Player) return;
        if (!entityBuffList.containsKey(livingEntity)) {
            entityBuffList.put(livingEntity, new EntityBuff());
        }
        EntityBuff entityBuff = entityBuffList.get(livingEntity);

        BuffData buffData = entityBuff.getGlobalBuffList().get(buffId);
        if (buffData != null) {
            RoleBuffRemoveEvents roleBuffAddEvents = new RoleBuffRemoveEvents(livingEntity, null, buffData);
            Bukkit.getPluginManager().callEvent(roleBuffAddEvents);
            if (roleBuffAddEvents.isCancelled()) return;

            entityBuff.getGlobalBuffList().remove(buffId);
            //立即更新属性
            AttributeHook.attribute.removeAttribute(livingEntity, "RoleSystem_GlobalBuff_" + buffId);
            AttributeHook.attribute.update(livingEntity);
            Main.log("移除实体buff " + buffId);
        }


    }


    /**
     * 移除全部buff
     *
     * @param livingEntity
     */
    public static void clearBuff(LivingEntity livingEntity) {
        if (livingEntity instanceof Player player) {
            PlayerData playerData = PlayerDataManager.getPlayerData(player);
            playerData.getGlobalBuffList().forEach((buffId, buffData) -> {
                AttributeHook.attribute.removeAttribute(livingEntity, "RoleSystem_GlobalBuff_" + buffId);
            });
            //角色列表检查
            playerData.getRoleDataMap().forEach((roleId, roleData) -> {
                roleData.getBuffList().forEach((buffId, buffData) -> {
                    AttributeHook.attribute.removeAttribute(livingEntity, "RoleSystem_RoleBuff_" + buffId);
                });
            });
            AttributeHook.attribute.update(player);
            Main.log("移除玩家全部buff");
        } else {
            if (!entityBuffList.containsKey(livingEntity)) {
                entityBuffList.put(livingEntity, new EntityBuff());
            }
            EntityBuff entityBuff = entityBuffList.get(livingEntity);
            entityBuff.getGlobalBuffList().forEach((buffId, buffData) -> {
                AttributeHook.attribute.removeAttribute(livingEntity, "RoleSystem_GlobalBuff_" + buffId);
            });
            AttributeHook.attribute.update(livingEntity);
            Main.log("移除实体全部buff");
        }
    }

    /**
     * 移除玩家指定角色的全部buff
     *
     * @param player
     * @param roleId
     */
    public static void clearBuff(Player player, String roleId) {
        PlayerData playerData = PlayerDataManager.getPlayerData(player);
        RoleData roleData;
        if(roleId == null){
            roleData = playerData.getUseRoleData();
        }else {
            roleData = playerData.getRoleDataMap().get(roleId);
        }
        if (roleData != null) {
            roleData.getBuffList().forEach((buffId, buffData) -> {
                AttributeHook.attribute.removeAttribute(player, "RoleSystem_RoleBuff_" + buffId);
            });
            AttributeHook.attribute.update(player);
            Main.log("移除玩家全部 " + roleId + " buff");
        }
    }


    /**
     * 移除一个buff
     *
     * @param player
     * @param buffId
     */
    public static void removeBuff(Player player, String buffId) {
        PlayerData playerData = PlayerDataManager.getPlayerData(player);
        BuffData buffData = playerData.getGlobalBuffList().get(buffId);
        if (buffData != null) {
            RoleBuffRemoveEvents roleBuffAddEvents = new RoleBuffRemoveEvents(player, null, buffData);
            Bukkit.getPluginManager().callEvent(roleBuffAddEvents);
            if (roleBuffAddEvents.isCancelled()) return;

            playerData.getGlobalBuffList().remove(buffId);
            //立即更新属性
            AttributeHook.attribute.removeAttribute(player, "RoleSystem_GlobalBuffBuff_" + buffId);
            AttributeHook.attribute.update(player);
            Main.log("移除玩家全局buff " + buffId);
        }


    }

    /**
     * 移除一个buff
     *
     * @param player
     * @param buffId
     */
    public static void removeBuff(Player player, String buffId, String roleId) {
        PlayerData playerData = PlayerDataManager.getPlayerData(player);
        RoleData roleData;
        if(roleId == null){
            roleData = playerData.getUseRoleData();
        }else {
            roleData = playerData.getRoleDataMap().get(roleId);
        }
        if (roleData == null) return;

        BuffData buffData = roleData.getBuffList().get(buffId);
        if (buffData != null) {
            RoleBuffRemoveEvents roleBuffAddEvents = new RoleBuffRemoveEvents(player, null, buffData);
            Bukkit.getPluginManager().callEvent(roleBuffAddEvents);
            if (roleBuffAddEvents.isCancelled()) return;

            roleData.getBuffList().remove(buffId);
            //只有当玩家使用的角色是对应的时候 才会立即更新他
            if (playerData.getUseRoleData() != null && playerData.getUseRoleData().getRoleId().equalsIgnoreCase(roleId)) {
                //立即更新属性
                AttributeHook.attribute.removeAttribute(player, "RoleSystem_RoleBuff_" + buffId);
                AttributeHook.attribute.update(player);
            }
            Main.log("移除玩家 " + roleId + " buff " + buffId);
        }
    }


    /**
     * 每0.25秒运行一次的定时任务
     * 用于处理buff列表
     */
    public static void scheduledTask() {
        //检查非玩家实体
        entityBuffList.forEach((livingEntity, entityBuff) -> {
            if (!livingEntity.isValid()) {
                entityBuffList.remove(livingEntity);
                return;
            }
            List<String> removeBuffList = new ArrayList<>();
            entityBuff.getGlobalBuffList().forEach((string, buffData) -> {
                if (buffData.timeCheck()) {
                    removeBuffList.add(buffData.getBuffId());
                }
            });
            Bukkit.getScheduler().runTask(Main.plugin, () -> {
                removeBuffList.forEach(buffId -> removeBuff(livingEntity, buffId));
            });

        });
        //检查玩家列表
        PlayerDataManager.allPlayerData.forEach((uuid, playerData) -> {
            Player player = Bukkit.getPlayer(uuid);
            if (player == null) return;
            List<String> removeBuffList = new ArrayList<>();
            //玩家全局buff检查
            playerData.getGlobalBuffList().forEach((buffId, buffData) -> {
                if (buffData.timeCheck()) {
                    removeBuffList.add(buffData.getBuffId());
                }
            });
            Bukkit.getScheduler().runTask(Main.plugin, () -> {
                removeBuffList.forEach(buffId -> removeBuff(player, buffId));
            });

            //角色列表检查
            playerData.getRoleDataMap().forEach((roleId, roleData) -> {
                List<String> removeRoleBuffList = new ArrayList<>();
                roleData.getBuffList().forEach((buffId, buffData) -> {
                    if (buffData.timeCheck()) {
                        removeRoleBuffList.add(buffData.getBuffId());
                    }
                });
                Bukkit.getScheduler().runTask(Main.plugin, () -> {
                    removeRoleBuffList.forEach(buffId -> removeBuff(player, buffId, roleId));
                });
            });
        });
    }

}

