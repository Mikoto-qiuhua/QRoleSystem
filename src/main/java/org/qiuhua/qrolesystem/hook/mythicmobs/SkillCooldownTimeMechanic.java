package org.qiuhua.qrolesystem.hook.mythicmobs;

import io.lumine.mythic.api.adapters.AbstractEntity;
import io.lumine.mythic.api.config.MythicLineConfig;
import io.lumine.mythic.api.skills.ITargetedEntitySkill;
import io.lumine.mythic.api.skills.SkillMetadata;
import io.lumine.mythic.api.skills.SkillResult;
import io.lumine.mythic.api.skills.placeholders.PlaceholderDouble;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.qiuhua.qrolesystem.modules.role.RoleData;
import org.qiuhua.qrolesystem.playerdata.PlayerData;
import org.qiuhua.qrolesystem.playerdata.PlayerDataManager;

public class SkillCooldownTimeMechanic implements ITargetedEntitySkill {
    private final String roleId;

    private final PlaceholderDouble valuePlaceholder;

    private final String key;


    public SkillCooldownTimeMechanic(MythicLineConfig mlc) {
        this.roleId = mlc.getString("role", null);
        this.key = mlc.getString("key", null);
        this.valuePlaceholder = mlc.getPlaceholderDouble("value", 0);
    }

    @Override
    public SkillResult castAtEntity(SkillMetadata skillMetadata, AbstractEntity abstractEntity) {
        Entity entity = abstractEntity.getBukkitEntity();
        if(entity instanceof Player player){
            PlayerData playerData = PlayerDataManager.getPlayerData(player);
            Double value = valuePlaceholder.get(skillMetadata,abstractEntity);
            RoleData roleData;
            if(roleId == null){
                roleData = playerData.getUseRoleData();
            }else {
                roleData = playerData.getRoleDataMap().get(roleId);
            }
            if(roleData != null && key != null && value != 0){
                roleData.setSkillCooldownTime(key, value);
            }
        }
        return SkillResult.SUCCESS;
    }




}
