package org.qiuhua.qrolesystem.modules.skill;

import lombok.Getter;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.qiuhua.qrolesystem.Main;
import org.qiuhua.qrolesystem.file.PluginConfig;
import org.qiuhua.qrolesystem.file.config.MessageConfig;
import org.qiuhua.qrolesystem.hook.EconomyHook;
import org.qiuhua.qrolesystem.hook.KetherFactoryHook;
import org.qiuhua.qrolesystem.hook.itemsearchdeduction.ItemSearchDeduction;
import org.qiuhua.qrolesystem.modules.role.RoleData;
import org.qiuhua.qrolesystem.modules.ui.RoleSystemUiHandler;
import org.qiuhua.qrolesystem.utils.StringTool;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SkillLevelData {
    /**
     * 这个等级数据的等级
     */
    @Getter
    private final Integer level;

    /**
     * 对应的配置
     */
    @Getter
    private final ConfigurationSection config;

    /**
     * ke条件
     */
    private final String condition;

    /**
     * 需要的钱
     */
    @Getter
    private final Double money;

    /**
     * 需要消耗的物品列表
     */
    @Getter
    private final Map<String, Integer> items = new HashMap<>();

    /**
     * 需要满足的角色等级
     */
    @Getter
    private final Integer roleLevel;

    /**
     * 需要的技能点数
     */
    @Getter
    private final Integer skillPoints;

    /**
     * 同角色其他技能的等级条件
     */
    @Getter
    private final Map<String, Integer> skillLevel = new HashMap<>();

    private final List<String> action = new ArrayList<>();



    public SkillLevelData(ConfigurationSection config, Integer level){
        this.level = level;
        this.config = config;
        this.condition = config.getString("condition", "");
        this.money = config.getDouble("money", 0);
        this.roleLevel = config.getInt("roleLevel", 0);
        this.skillPoints = config.getInt("skillPoints", 0);
        this.action.addAll(config.getStringList("action"));
        //处理技能列表
        config.getStringList("skillLevel").forEach(s -> {
            // 1.按 "::" 分割字符串
            String[] parts = s.split("::");
            // 2.获取数字部分（如果没有则默认 1）
            int number;
            if(parts.length > 1) {
                try{
                    number = Integer.parseInt(parts[1]); // 尝试转数字
                }catch(NumberFormatException e) {
                    number = 1; //如果不是数字，设为1
                }
            }else{
                number = 1; //如果没有 "::" 后的内容，设为 1
            }
            skillLevel.put(parts[0], number);
        });

        //处理物品列表
        config.getStringList("items").forEach(string -> {
            // 1.按 "::" 分割字符串
            String[] parts = string.split("::");
            // 2.获取数字部分（如果没有则默认 1）
            int number;
            if(parts.length > 1) {
                try{
                    number = Integer.parseInt(parts[1]); // 尝试转数字
                }catch(NumberFormatException e) {
                    number = 1; //如果不是数字，设为1
                }
            }else{
                number = 1; //如果没有 "::" 后的内容，设为 1
            }
            items.put(StringTool.colorCodeConversion(parts[0]), number);
        });
    }


    /**
     * 执行升级动作
     * @param player
     */
    public void runActions(Player player){
        KetherFactoryHook.parseKether(action, player, new HashMap<>());
    }


    /**
     * 检查升级条件是否满足
     */
    public Boolean checkCondition(Player player, RoleData roleData, Boolean sendMeg) {
        //检查ke条件
        if(condition != null && !condition.isEmpty()){
            if(!(Boolean) KetherFactoryHook.parseKether(condition, player,new HashMap<>()).getNow(null)){
                if (sendMeg){
                    MessageConfig.sendMessage(player, RoleSystemUiHandler.arcartXUI, PluginConfig.messageConfig.getSkillUpLevelFailCondition());
                }
                Main.log("玩家 " + player.getName() + " 升级技能条件不足");
                return false;
            }
        }
        //检查money够不够
        if(EconomyHook.getEconomy().getBalance(player) < money){
            if (sendMeg){
                MessageConfig.sendMessage(player, RoleSystemUiHandler.arcartXUI, PluginConfig.messageConfig.getSkillUpLevelFailMoney());
            }
            Main.log("玩家 " + player.getName() + " 升级技能money不足 " + money);
            return false;
        }
        //检查前置技能
        if(!checkSkillRequirements(skillLevel, roleData.getSkillLevelMap())){
            if (sendMeg){
                MessageConfig.sendMessage(player, RoleSystemUiHandler.arcartXUI, PluginConfig.messageConfig.getSkillUpLevelFailLevel());
            }
            Main.log("玩家 " + player.getName() + " 升级技能需要的前置技能等级不足");
            return false;
        }
        //检查角色等级
        if(roleData.getLevel() < roleLevel){
            if (sendMeg){
                MessageConfig.sendMessage(player, RoleSystemUiHandler.arcartXUI, PluginConfig.messageConfig.getSkillUpLevelFailRole());
            }
            Main.log("玩家 " + player.getName() + " 升级技能需要的角色等级不足 " + roleLevel);
            return false;
        }
        if(roleData.getSkillPoints() < skillPoints){
            if (sendMeg){
                MessageConfig.sendMessage(player, RoleSystemUiHandler.arcartXUI, PluginConfig.messageConfig.getSkillUpLevelFailPoints());
            }
            Main.log("玩家 " + player.getName() + " 升级技能需要的技能点不足 " + skillPoints);
            return false;
        }



        //检查物品
        for(Map.Entry<String, Integer> entry : items.entrySet()){
            int have = 0;
            Integer value = entry.getValue();
            String name = entry.getKey();
            //寻找物品并提供数量
            Map<ItemStack, Integer> map = ItemSearchDeduction.getItemSearchDeductionSystem(player).searchItem(player, name);
            // 遍历Map中的值，将它们相加
            for (int a : map.values()) {
                have += a;
            }
            //如果物品小于需要的 那就不能升级
            if(have < value){
                Main.log("玩家 " + player.getName() +  " 升级技能需要的物品 " + name + " 不足 " + value);
                if (sendMeg){
                    MessageConfig.sendMessage(player, RoleSystemUiHandler.arcartXUI, PluginConfig.messageConfig.getSkillUpLevelFailItem());
                }
                return false;
            }
        }
        return true;
    }

    /**
     * 检查技能要求
     * @param skills
     * @param skillMap
     * @return
     */
    private boolean checkSkillRequirements(Map<String, Integer> skills, Map<String, Integer> skillMap) {
        if (skills.isEmpty()) {
            return true;
        }

        return skills.entrySet().stream()
                .allMatch(entry -> {
                    String skillName = entry.getKey();
                    int requiredLevel = entry.getValue();
                    Integer playerLevel = skillMap.get(skillName);

                    if (requiredLevel > 0) {
                        // 正常需求：玩家等级必须≥需求等级
                        return playerLevel != null && playerLevel >= requiredLevel;
                    } else if (requiredLevel == 0) {
                        // 特殊需求：玩家等级必须=0
                        return playerLevel == null || playerLevel == 0;
                    }
                    // 理论上不应该有负数需求，但这里处理为false
                    return false;
                });
    }

}
