package org.qiuhua.qrolesystem.hook.mythicmobs;

import io.lumine.mythic.api.adapters.AbstractEntity;
import io.lumine.mythic.api.config.MythicLineConfig;
import io.lumine.mythic.api.skills.conditions.IEntityCondition;
import io.lumine.mythic.bukkit.utils.numbers.RangedInt;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.qiuhua.qrolesystem.modules.role.RoleData;
import org.qiuhua.qrolesystem.modules.skill.RoleSkillData;
import org.qiuhua.qrolesystem.playerdata.PlayerData;
import org.qiuhua.qrolesystem.playerdata.PlayerDataManager;

import java.util.UUID;


public class SkillLevelCondition implements IEntityCondition {

    private final String tag;
    private final String roleId;
    private final String level;

    public SkillLevelCondition(MythicLineConfig config) {
        this.tag = config.getString("skill").replaceAll("\\s", "");
        this.level = config.getString("value");
        this.roleId = config.getString("roleId",null);
    }

    @Override
    public boolean check(AbstractEntity abstractEntity) {
        Entity entity = abstractEntity.getBukkitEntity();
        if(entity instanceof Player player){
            PlayerData playerData = PlayerDataManager.getPlayerData(player);
            RoleData roleData;
            if(roleId == null){
                roleData = playerData.getUseRoleData();
            }else {
                roleData = playerData.getRoleDataMap().get(roleId);
            }
            if(roleData == null) return false;
            RoleSkillData roleSkillData = roleData.getSkillMap().get(tag);
            if (roleSkillData == null) return false;
            Integer skillLevel = roleSkillData.getLevel();
            return (new RangedInt(level).equals(skillLevel));
        }
        return false;
    }

}
