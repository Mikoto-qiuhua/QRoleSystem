package org.qiuhua.qrolesystem.modules.triggers;

import io.lumine.mythic.api.skills.SkillMetadata;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.qiuhua.qrolesystem.Main;
import org.qiuhua.qrolesystem.hook.MythicHook;
import org.qiuhua.qrolesystem.modules.role.SlotData;
import org.qiuhua.qrolesystem.modules.skill.SkillDataManager;
import org.qiuhua.qrolesystem.modules.role.RoleData;

import javax.annotation.Nullable;
import java.util.Map;

public class TaskTriggers implements ITriggers{

    private final String type;

    private final Integer value;

    private final String skillType;

    private final String skill;

    private final SlotData slotData;

    public TaskTriggers(String type, Map<?,?> map, RoleData roleData){
        this.type = type;
        String value = (String) map.get("value");
        if(isInt(value)){
            this.value = Integer.parseInt(value);
        }else {
            this.value = 20;
        }
        this.skillType = (String) map.get("skillType");
        this.skill = (String) map.get("skill");
        SlotData slotData = null;
        if(skillType != null && skillType.equalsIgnoreCase("equip")){
            slotData = roleData.getEquipMap().get(skill);
        }
        this.slotData = slotData;

    }

    @Override
    @Nullable
    public String getType() {
        return this.type;
    }

    @Override
    @Nullable
    public Object getValue() {
        return this.value;
    }

    @Override
    @Nullable
    public String getSkill() {
        return this.skill;
    }

    @Override
    public Double getDoubleValue() {
        return null;
    }

    @Override
    public String getStringValue() {
        return null;
    }

    @Override
    @Nullable
    public String getSkillType(){
        return this.skillType;
    }

    @Override
    public Integer getIntegerValue() {
        return null;
    }

    @Override
    public void castSkill(Player player, RoleData roleData) {
        String skill = this.skill;
        if(skillType == null) return;
        //释放角色技能
        if(skillType.equalsIgnoreCase("role")){
            if(roleData.getSkillMap().containsKey(skill)){
                String finalSkill = skill;
                Bukkit.getScheduler().runTask(Main.plugin, ()->{
                    roleData.getSkillMap().get(finalSkill).cast(player);
                });
            }
            return;
        }
        if(skillType.equalsIgnoreCase("equip") && slotData != null){
            skill = slotData.getSkill();
        }
        SkillMetadata skillMetadata = MythicHook.getSkillMetadata(player, skill);
        MythicHook.castSkill(skill, skillMetadata);
    }

    private boolean isInt(String str){
        try {
            Integer.parseInt(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
