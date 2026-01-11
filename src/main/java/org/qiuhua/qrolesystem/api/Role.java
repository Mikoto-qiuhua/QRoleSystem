package org.qiuhua.qrolesystem.api;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.qiuhua.qrolesystem.modules.AttributesData;
import org.qiuhua.qrolesystem.modules.buff.BuffData;
import org.qiuhua.qrolesystem.modules.buff.BuffManager;
import org.qiuhua.qrolesystem.modules.buff.EntityBuff;
import org.qiuhua.qrolesystem.modules.role.RoleData;
import org.qiuhua.qrolesystem.modules.skill.RoleSkillData;
import org.qiuhua.qrolesystem.playerdata.PlayerData;
import org.qiuhua.qrolesystem.playerdata.PlayerDataManager;
import priv.seventeen.artist.arcartx.api.ArcartXAPI;


public class Role {

    /**
     * 获取指定角色的等级 角色id为null时返回当前角色的
     * @param player
     * @param roleId
     * @return 返回结果
     */
    public static Integer getRoleLevel(Player player, String roleId) {
        int value = 0;
        PlayerData playerData = PlayerDataManager.getPlayerData(player);
        RoleData roleData;
        if(roleId == null){
            roleData = playerData.getUseRoleData();
        }else {
            roleData = playerData.getRoleDataMap().get(roleId);
        }
        if(roleData != null){
            value = roleData.getLevel();
        }
        return value;
    }


    /**
     * 获取指定角色的基础属性 角色id为null时返回当前角色的
     * @param player
     * @param key
     * @param roleId
     * @return
     */
    public static Double getRoleAttribute(Player player, String key, String roleId) {
        Double value = 0.0;
        PlayerData playerData = PlayerDataManager.getPlayerData(player);
        RoleData roleData;
        if(roleId == null){
            roleData = playerData.getUseRoleData();
        }else {
            roleData = playerData.getRoleDataMap().get(roleId);
        }
        if(roleData != null){
            AttributesData attributesData = roleData.getAttributesDataMap().get(key);
            if(attributesData != null){
                value = attributesData.result(roleData.getLevel());
            }
        }
        return value;
    }


    /**
     * 获取指定角色的技能等级 角色id为null时返回当前角色的
     * @param player
     * @param skillId
     * @param roleId
     * @return 返回结果
     */
    public static Integer getRoleSkillLevel(Player player, String skillId, String roleId) {
        int value = 0;
        PlayerData playerData = PlayerDataManager.getPlayerData(player);
        RoleData roleData;
        if(roleId == null){
            roleData = playerData.getUseRoleData();
        }else {
            roleData = playerData.getRoleDataMap().get(roleId);
        }
        if(roleData != null){
            RoleSkillData roleSkillData = roleData.getSkillMap().get(skillId);
            if(roleSkillData != null){
                value = roleSkillData.getDisplayLevel();
            }
        }
        return value;
    }



    /**
     * 获取指定角色的技能属性 角色id为null时返回当前角色的
     * @param player
     * @param skillId
     * @param roleId
     * @return 返回结果
     */
    public static Double getRoleSkillAttribute(Player player, String skillId, String key, String roleId) {
        Double value = 0.0;
        PlayerData playerData = PlayerDataManager.getPlayerData(player);
        RoleData roleData;
        if(roleId == null){
            roleData = playerData.getUseRoleData();
        }else {
            roleData = playerData.getRoleDataMap().get(roleId);
        }
        if(roleData != null){
            RoleSkillData roleSkillData = roleData.getSkillMap().get(skillId);
            if(roleSkillData != null && roleSkillData.getAttributesDataMap().containsKey(key)){
                AttributesData attributesData = roleSkillData.getAttributesDataMap().get(key);
                value = attributesData.result(roleSkillData.getDisplayLevel());
            }
        }
        return value;
    }





    /**
     * 获取角色血量
     * @param player
     * @param roleId
     * @return
     */
    public static Double getRoleHealth(Player player, String roleId) {
        double value = 0.0;
        PlayerData playerData = PlayerDataManager.getPlayerData(player);
        RoleData roleData;
        if(roleId == null){
            roleData = playerData.getUseRoleData();
        }else {
            roleData = playerData.getRoleDataMap().get(roleId);
        }
        if(roleData != null){
            value = roleData.getCurrentHealth();
        }

        return value;
    }

    /**
     * 获取角色最大血量
     * @param player
     * @param roleId
     * @return
     */
    public static Double getRoleHealthMax(Player player, String roleId) {
        double value = 0.0;
        PlayerData playerData = PlayerDataManager.getPlayerData(player);
        RoleData roleData;
        if(roleId == null){
            roleData = playerData.getUseRoleData();
        }else {
            roleData = playerData.getRoleDataMap().get(roleId);
        }
        if(roleData != null){
            value = roleData.getMaxHealth();
        }
        return value;
    }





}
