package org.qiuhua.qrolesystem.api;



import org.bukkit.entity.Player;
import org.qiuhua.qrolesystem.Main;
import org.qiuhua.qrolesystem.modules.role.RoleData;
import org.qiuhua.qrolesystem.playerdata.PlayerData;
import org.qiuhua.qrolesystem.playerdata.PlayerDataManager;

import java.util.UUID;

public class SuitTag {


    /**
     * 获取指定角色的套装标签 角色id为null时返回当前角色的
     * @param uuid 玩家uuid
     * @param tag 套装名称
     * @param roleId 角色名称
     * @return 返回结果
     */
    public static Integer getTagValue(UUID uuid, String tag, String roleId){
        int tagValue = 0;
        PlayerData playerData = PlayerDataManager.getPlayerData(uuid);
        if(playerData == null) return tagValue;
        RoleData roleData = null;
        if(roleId == null){
            roleData = playerData.getUseRoleData();
        }else if (playerData.getRoleDataMap().containsKey(roleId)){
            roleData = playerData.getRoleDataMap().get(roleId);
        }
        if(roleData == null || !roleData.getEquipSuit().containsKey(tag)) return tagValue;
        tagValue = roleData.getEquipSuit().get(tag);
        return tagValue;
    }



    /**
     * 获取指定角色的套装标签 角色id为null时返回当前角色的
     * @param player 玩家
     * @param tag 套装名称
     * @param roleId 角色名称
     * @return 返回结果
     */
    public static Integer getTagValue(Player player, String tag, String roleId){
        int tagValue = 0;
        PlayerData playerData = PlayerDataManager.getPlayerData(player);
        if(playerData == null) return tagValue;
        RoleData roleData = null;
        if(roleId == null){
            roleData = playerData.getUseRoleData();
        }else if (playerData.getRoleDataMap().containsKey(roleId)){
            roleData = playerData.getRoleDataMap().get(roleId);
        }
        if(roleData == null || !roleData.getEquipSuit().containsKey(tag)) {
            return tagValue;
        };
        tagValue = roleData.getEquipSuit().get(tag);
        return tagValue;
    }

}
