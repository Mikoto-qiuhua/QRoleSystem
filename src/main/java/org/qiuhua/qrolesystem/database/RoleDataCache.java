package org.qiuhua.qrolesystem.database;

import org.bukkit.inventory.ItemStack;
import org.qiuhua.qrolesystem.file.PluginConfig;
import org.qiuhua.qrolesystem.modules.role.RoleData;
import org.qiuhua.qrolesystem.modules.state.HealthState;
import org.qiuhua.qrolesystem.modules.state.UnlockedState;
import org.qiuhua.qrolesystem.modules.state.UseState;
import org.qiuhua.qrolesystem.utils.ItemTool;

import java.util.HashMap;
import java.util.Map;

public class RoleDataCache {

    private final Integer level;

    private final UnlockedState unlockedState;

    private final HealthState healthState;

    private final Double maxHealth;

    private final Double currentHealth;

    private final Integer exp;

    private final Map<String, String> equipMap = new HashMap<>();

    private final Map<String, Integer> skillMap = new HashMap<>();

    private final Map<String, Double> customBarMap = new HashMap<>();

    private final Integer skillPoints;

    public RoleDataCache(RoleData roleData){
        //角色等级
        level = roleData.getLevel();
        //角色解锁状态
        unlockedState = roleData.getUnlockedState();
        //角色存活状态
        healthState = roleData.getHealthState();
        //角色 最大生命值
        maxHealth = roleData.getMaxHealth();
        //角色当前生命值
        currentHealth = roleData.getCurrentHealth();
        //角色当前经验值
        exp = roleData.getExp();
        //角色技能点
        skillPoints = roleData.getSkillPoints();
        //处理角色装备
        roleData.getEquipMap().forEach((slotId, slotData) -> {
            ItemStack itemStack = slotData.getItemStack();
            if(itemStack != null){
                equipMap.put(slotId, ItemTool.serializeItemStackBase64(itemStack));
            }
        });
        //处理角色技能
        roleData.getSkillMap().forEach((skillId, skillData) -> {
            skillMap.put(skillId, skillData.getLevel());
        });
        //处理机制条
        roleData.getCustomBarDataMap().forEach(((customBarId, customBarData) -> {
            customBarMap.put(customBarId, customBarData.getValue());
        }));

    }


    public void recoverRoleData(RoleData roleData){
        roleData.setMaxHealth(maxHealth);
        roleData.setLevel(level);
        roleData.setUnlockedState(unlockedState);
        roleData.setHealthState(healthState);
        roleData.setExp(exp);
        roleData.setCurrentHealth(currentHealth);
        roleData.setSkillPoints(skillPoints);
        roleData.getEquipMap().forEach((slotId, slotData) -> {
            String string = equipMap.get(slotId);
            if(string != null && !string.isEmpty()){
                ItemStack itemStack = ItemTool.deserializeItemStackBase64(string);
                slotData.putItemStack(itemStack);
            }
        });
        roleData.getSkillMap().forEach((skillId, skillData) -> {
            Integer level = skillMap.get(skillId);
            if(level != null){
                skillData.setLevel(level);
            }
        });
        roleData.getCustomBarDataMap().forEach(((customBarId, customBarData) -> {
            Double value = customBarMap.get(customBarId);
            if(value != null){
                customBarData.setValue(value);
            }
        }));
    }



}
