package org.qiuhua.qrolesystem.hook.mythicmobs;

import io.lumine.mythic.api.adapters.AbstractEntity;
import io.lumine.mythic.api.config.MythicLineConfig;
import io.lumine.mythic.api.skills.conditions.IEntityCondition;
import io.lumine.mythic.bukkit.utils.numbers.RangedInt;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.qiuhua.qrolesystem.api.SuitTag;


import java.util.UUID;

public class SuitsTagCondition implements IEntityCondition {

    private final String tag;
    private final String value;
    private final String roleId;


    public SuitsTagCondition(MythicLineConfig config) {
        //包含标签
        this.tag = config.getString("tag").replaceAll("\\s", "");
        this.value = config.getString("value");
        this.roleId = config.getString("roleId",null);
    }

    @Override
    public boolean check(AbstractEntity abstractEntity) {
        Entity entity = abstractEntity.getBukkitEntity();
        if(entity instanceof Player player){
            int suitTag = SuitTag.getTagValue(player, tag, roleId);
            return (new RangedInt(value).equals(suitTag));
        }
        return false;
    }

}
