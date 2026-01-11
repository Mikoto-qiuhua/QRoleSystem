package org.qiuhua.qrolesystem.hook.mythicmobs;

import io.lumine.mythic.api.adapters.AbstractEntity;
import io.lumine.mythic.api.config.MythicLineConfig;
import io.lumine.mythic.api.skills.conditions.IEntityCondition;
import io.lumine.mythic.bukkit.utils.numbers.RangedInt;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.qiuhua.qrolesystem.api.SuitTag;
import org.qiuhua.qrolesystem.modules.buff.BuffData;
import org.qiuhua.qrolesystem.modules.buff.BuffManager;
import org.qiuhua.qrolesystem.modules.role.RoleData;
import org.qiuhua.qrolesystem.playerdata.PlayerData;
import org.qiuhua.qrolesystem.playerdata.PlayerDataManager;


public class BuffCondition implements IEntityCondition {

    private final String tag;
    private final String roleId;


    public BuffCondition(MythicLineConfig config) {
        this.tag = config.getString("buff").replaceAll("\\s", "");
        this.roleId = config.getString("roleId",null);
    }

    @Override
    public boolean check(AbstractEntity abstractEntity) {
        Entity entity = abstractEntity.getBukkitEntity();
        if(entity instanceof Player player){
            PlayerData playerData = PlayerDataManager.getPlayerData(player);
            if(playerData.getGlobalBuffList().containsKey(tag)){
                return true;
            }
            if(roleId == null && playerData.getUseRoleData().getBuffList().containsKey(tag)){
                return true;
            }
            if(roleId != null){
                RoleData roleData = playerData.getRoleDataMap().get(roleId);
                return roleData != null && roleData.getBuffList().containsKey(tag);
            }

        }else {
            return BuffManager.entityBuffList.containsKey((LivingEntity) entity) && BuffManager.entityBuffList.get((LivingEntity) entity).getGlobalBuffList().containsKey(tag);
        }

        return false;
    }

}
