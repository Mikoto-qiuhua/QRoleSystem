package org.qiuhua.qrolesystem.modules.triggers;

import org.bukkit.entity.Player;
import org.qiuhua.qrolesystem.modules.role.RoleData;

public interface ITriggers {
    String getType();
    Object getValue();
    String getSkill();
    Double getDoubleValue();
    String getStringValue();
    String getSkillType();
    Integer getIntegerValue();
    void castSkill(Player player, RoleData roleData);



}
