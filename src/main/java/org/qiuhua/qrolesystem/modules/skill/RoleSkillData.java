package org.qiuhua.qrolesystem.modules.skill;

import io.lumine.mythic.api.skills.SkillMetadata;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.qiuhua.qrolesystem.Main;
import org.qiuhua.qrolesystem.api.event.RoleSkillCastEvent;
import org.qiuhua.qrolesystem.api.event.RoleSkillLevelReduceEvent;
import org.qiuhua.qrolesystem.api.event.RoleSkillLevelUpEvent;
import org.qiuhua.qrolesystem.file.PluginConfig;
import org.qiuhua.qrolesystem.file.config.MessageConfig;
import org.qiuhua.qrolesystem.hook.EconomyHook;
import org.qiuhua.qrolesystem.hook.MythicHook;
import org.qiuhua.qrolesystem.hook.itemsearchdeduction.ItemSearchDeduction;
import org.qiuhua.qrolesystem.modules.AttributesData;
import org.qiuhua.qrolesystem.modules.custombar.CustomBarData;
import org.qiuhua.qrolesystem.modules.role.RoleData;
import org.qiuhua.qrolesystem.modules.ui.RoleSystemUiHandler;
import org.qiuhua.qrolesystem.utils.StringTool;

import javax.annotation.Nullable;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class RoleSkillData {


    @Getter
    private final String id;

    @Getter
    private final FileConfiguration config;

    /**
     * 自定义数据包
     */
    private final Map<String, Object> packet = new HashMap<>();

    /**
     * 当前剩余冷却时间
     *  这里需要使用技能去给他设置冷却时间 这样更加灵活 例如冷却缩减或者减少已经在冷却的技能cd
     *  冷却完成后会变成null
     */
    @Getter
    @Setter
    private Double cooldownTime;

    /**
     * 技能等级
     */
    @Getter
    @Setter
    private Integer level = 0;

    /**
     * 额外的技能等级 获取属性时的计算会包含这个等级 但升级技能不会
     */
    @Getter
    @Setter
    private Integer extraLevel = 0;

    /**
     * 机制条id
     */
    @Getter
    private final String customBarId;
    /**
     * 机制条扣除的值
     */
    @Getter
    private final String customBarValue;

    /**
     * 每个等级的经验数据
     */
    @Getter
    private final NavigableMap<Integer, SkillLevelData> levelDataMap = new TreeMap<>();

//    /**
//     * mm技能数据
//     */
//    @Getter
//    private final SkillData skillData;


    /**
     * 存储了当前技能自身提供的属性数据
     */
    @Getter
    private final Map<String, AttributesData> attributesDataMap = new HashMap<>();

    private final RoleData roleData;

    public RoleSkillData(String id, FileConfiguration config, RoleData roleData){
        this.id = id;
        this.config = config;
        this.level = config.getInt("Level.base", 0);
//        this.skillData = SkillDataManager.allSkillDataMap.get(id);
        this.roleData = roleData;
        this.cooldownTime = config.getDouble("Cooldown", 0);
        if(this.cooldownTime == 0) this.cooldownTime = null;
        //处理自定义数据包
        ConfigurationSection packetSection = config.getConfigurationSection("Packet");
        if(packetSection != null){
            for (String key : packetSection.getKeys(false)) {
                packet.put(key, packetSection.get(key));
            }
        }

        //处理消耗机制条
        customBarId = config.getString("ConsumeCustomBar.customBarId", null);
        customBarValue = config.getString("ConsumeCustomBar.value", null);

        //加载等级配置
        ConfigurationSection levelSection = config.getConfigurationSection("Level.key");
        for(String key : levelSection.getKeys(false)){
            Integer level = Integer.parseInt(key);
            SkillLevelData skillLevelData = new SkillLevelData(levelSection.getConfigurationSection(key), level);
            levelDataMap.put(level, skillLevelData);
        }

        //初始化属性数据
        ConfigurationSection attributesSection = config.getConfigurationSection("Attributes");
        for(String key : attributesSection.getKeys(false)){
            AttributesData attributesData = new AttributesData(key, attributesSection.getConfigurationSection(key));
            attributesDataMap.put(key, attributesData);
        }


        Main.log("成功加载角色技能 " + id);
        Main.log("加载属性数据 " + attributesDataMap.size() + " 个");
        Main.log("加载自定义数据包 " + packet.size() + " 个");

    }


    /**
     * 触发技能
     * @param player
     * @return
     */
    public Boolean cast(Player player){
        //Main.log("释放技能 " + id);
        SkillData skillData = getSkillData();
        if(level == 0){
            Main.log(player.getName() + " 技能 " + id + " 未学习");
            return false;
        }
        //检查冷却时间
        if(cooldownTime != null){
            skillData.getCooldownsMechanicsList().forEach(skillMechanics -> {
                skillMechanics.cast(player);
            });
            Main.log(player.getName() + " 技能 " + id + " 未冷却完成 " + cooldownTime);
            return false;
        }
        CustomBarData customBarData = roleData.getCustomBarDataMap().get(customBarId);
        if(customBarData == null) return false;
        Double customBarValue = getCustomBarValue(player);
        //如果可以扣除
        if(customBarData.isDeduct(customBarValue, player)){

            Map<String, SkillMetadata> stringSkillMetadataMap = new HashMap<>();
            skillData.getSkillMechanicsList().forEach(skillMechanics -> {
                Map.Entry<String, SkillMetadata> entry = skillMechanics.getSkillMetadata(player);
                if(entry != null){
                    stringSkillMetadataMap.put(entry.getKey(), entry.getValue());
                }
            });

            RoleSkillCastEvent roleSkillCastEvent = new RoleSkillCastEvent(player, roleData, this, stringSkillMetadataMap.values().stream().toList());
            Bukkit.getServer().getPluginManager().callEvent(roleSkillCastEvent);
            if(roleSkillCastEvent.isCancelled()) return false;
            customBarData.deduct(customBarValue, player);
            stringSkillMetadataMap.forEach(MythicHook::castSkill);


            Main.log(player.getName() + " 技能 " + id + " 成功释放");
            return true;
        }else {
            Main.log(player.getName() + " 技能 " + id + " 机制值不足 " + customBarValue);
            return false;
        }
    }


    /**
     * 获取需要的机制条消耗值
     * @param player
     * @return
     */
    public Double getCustomBarValue(Player player){
        String string = customBarValue;
        if(isDouble(string)){
            return Double.parseDouble(string);
        }
        //处理变量
        if(string.contains("%")){
            string = StringTool.papiString(player, string);
            if(isDouble(string)){
                return Double.parseDouble(string);
            }
        }
        //创建批量替换占位符
        Map<String, String> replacements = new HashMap<>();
        attributesDataMap.forEach((key, value) -> {
            Double result = value.result(level);
            String newKey = "{" + key + "}";
            replacements.put(newKey, result.toString());
        });
        string = StringTool.replacePlaceholders(string, replacements);
        if(isDouble(string)){
            return Double.parseDouble(string);
        }
        return 0.0;
    }


    public SkillData getSkillData(){
        return SkillDataManager.allSkillDataMap.get(id);
    }


    /**
     * 使用指定玩家来解析自定义包中的变量
     *
     *
     *
     *
     * @param player
     * @return
     */
    public Map<String, Object> getPacket(Player player){
        Map<String, Object> packet = new HashMap<>(this.packet);
        SkillLevelData skillLevelData = getLevelData(level+1);
        Boolean isUpLevel;
        if(skillLevelData == null){
            isUpLevel = false;
        }else {
            isUpLevel = skillLevelData.checkCondition(player, roleData, false);
        }

        for (Map.Entry<String, Object> entry : packet.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            if(value instanceof List){
                List<String> list = StringTool.papiString(player, (List<String>) value);
                if(key.equalsIgnoreCase("info")){
                    //创建批量替换占位符
                    Map<String, String> replacements = new HashMap<>();
                    //添加属性数据
                    attributesDataMap.forEach((id, attributesData) -> {
                        Double result = attributesData.result(level);
                        String newKey = "{" + id + "}";
                        replacements.put(newKey, result.toString());
                    });
                    replacements.put("{level}", level.toString());
                    replacements.put("{levelMax}", levelDataMap.lastKey().toString());
                    replacements.put("{extraLevel}", extraLevel.toString());
                    replacements.put("{disPlayLevel}", String.valueOf(getDisplayLevel()));
                    if(skillLevelData == null){
                        replacements.put("{isUpLevel}", isUpLevel.toString());
                        replacements.put("{money}", "0");
                        replacements.put("{roleLevel}", "0");
                        replacements.put("{skillPoints}", "0");
                    }else {
                        replacements.put("{isUpLevel}", isUpLevel.toString());
                        replacements.put("{money}", skillLevelData.getMoney().toString());
                        replacements.put("{roleLevel}", skillLevelData.getRoleLevel().toString());
                        replacements.put("{skillPoints}", skillLevelData.getSkillPoints().toString());
                    }
                    //获取替换完占位符的结果
                    list = StringTool.replacePlaceholders(list, replacements);
                    if(skillLevelData != null){
                        int itemsIndex = list.indexOf("{items}");
                        //获取物品列表
                        List<String> items = new ArrayList<>();
                        skillLevelData.getItems().forEach((itemId, v) -> {
                            items.add(itemId + " -> " + v);
                        });

                        if (itemsIndex != -1) {
                            //移除"{items}"行
                            list.remove(itemsIndex);
                            //在原来的位置插入新列表
                            list.addAll(itemsIndex, items);
                        }
                        //获取技能列表
                        List<String> skills = new ArrayList<>();
                        skillLevelData.getSkillLevel().forEach((skillId, v) -> {
                            skills.add(skillId + " -> " + v);
                        });
                        int skillsIndex = list.indexOf("{skillLevel}");
                        if (skillsIndex != -1) {
                            //移除"{items}"行
                            list.remove(skillsIndex);
                            //在原来的位置插入新列表
                            list.addAll(skillsIndex, skills);
                        }
                    }else {
                        int skillsIndex = list.indexOf("{skillLevel}");
                        if (skillsIndex != -1) {
                            //移除"{items}"行
                            list.remove(skillsIndex);
                        }
                        int itemsIndex = list.indexOf("{items}");
                        if (itemsIndex != -1) {
                            //移除"{items}"行
                            list.remove(itemsIndex);
                        }
                    }




                }
                packet.put(key, list);
            }else {
                packet.put(key, StringTool.papiString(player, value.toString()));
            }
        }
        packet.put("level", level);
        packet.put("levelMax", levelDataMap.lastKey());
        packet.put("isUpLevel", isUpLevel.toString());
        packet.put("extraLevel", extraLevel.toString());
        packet.put("disPlayLevel", String.valueOf(getDisplayLevel()));
        return packet;
    }


    /**
     * 提升技能等级
     * @return
     */
    public Boolean upSkillLevel(Player player){
        SkillLevelData skillLevelData = getLevelData(level+1);
        if(skillLevelData == null) return false;
        //如果不能升级
        if(!skillLevelData.checkCondition(player, roleData, true)) return false;
        RoleSkillLevelUpEvent roleSkillLevelUpEvent = new RoleSkillLevelUpEvent(player, roleData, skillLevelData, this);
        Bukkit.getServer().getPluginManager().callEvent(roleSkillLevelUpEvent);
        if(roleSkillLevelUpEvent.isCancelled()) return false;

        //扣相关东西
        //money
        EconomyHook.deductMoney(player, skillLevelData.getMoney());
        //扣除需要的材料
        ItemSearchDeduction.getItemSearchDeductionSystem(player).delAdvanceSupplies(player, skillLevelData.getItems());
        //扣除技能点
        roleData.setSkillPoints(roleData.getSkillPoints() - skillLevelData.getSkillPoints());

        level++;
        skillLevelData.runActions(player);
        Main.log("玩家 " + player.getName() + " 升级技能成功");
        MessageConfig.sendMessage(player, RoleSystemUiHandler.arcartXUI, PluginConfig.messageConfig.getSkillUpLevel());
        return true;
    }


    /**
     * 降低技能等级
     * @param player 玩家对象
     * @return 是否成功降级
     */
    public boolean reduceSkillLevel(Player player) {
        // 检查当前技能等级是否为0（无法降级）
        if(this.level == 0){
            return false;
        }
        // 获取当前等级数据
        SkillLevelData currentLevelData = getLevelData(this.level);
        if(currentLevelData == null){
            return false;
        }
        // 检查是否有其他技能依赖当前技能
        for(Map.Entry<String, RoleSkillData> entry : roleData.getSkillMap().entrySet()){
            String otherSkillId = entry.getKey();
            //如果是当前技能就跳过
            if(otherSkillId.equalsIgnoreCase(this.id)) continue;
            RoleSkillData otherSkill = entry.getValue();
            SkillLevelData otherLevelData = otherSkill.getLevelData(otherSkill.getLevel());
            if(otherLevelData == null || otherSkill.getLevel() == 0) continue;
            if(otherLevelData.getSkillLevel().containsKey(this.id) && this.level == otherLevelData.getSkillLevel().get(this.id)){
                Main.log("玩家 " + player.getName() + " 降级技能失败 技能 " + otherSkill.id + " 依赖 " + this.id + " -> "  + otherLevelData.getSkillLevel().get(this.id));
                MessageConfig.sendMessage(player, RoleSystemUiHandler.arcartXUI, PluginConfig.messageConfig.getSkillReduceLevelFail());
                return false;
            }
        }
        RoleSkillLevelReduceEvent roleSkillLevelReduceEvent = new RoleSkillLevelReduceEvent(player, roleData, currentLevelData, this);
        Bukkit.getServer().getPluginManager().callEvent(roleSkillLevelReduceEvent);
        if(roleSkillLevelReduceEvent.isCancelled()) return false;

        //回退技能点
        roleData.setSkillPoints(roleData.getSkillPoints() + currentLevelData.getSkillPoints());
        level--;
        Main.log("玩家 " + player.getName() + " 降级技能成功");
        MessageConfig.sendMessage(player, RoleSystemUiHandler.arcartXUI, PluginConfig.messageConfig.getSkillReduceLevel());
        return true;
    }


    /**
     * 获取展示等级 包含额外等级
     * @return
     */
    public Integer getDisplayLevel(){
        return this.level + this.extraLevel;
    }





    /**
     * 获取 ≥level 的最小等级数据（如level=5，{3:A,6:B}返回B）
     * @param level 目标等级（必须 ≥1）
     * @return 对应的LevelData，若无更高等级则返回null
     */
    @Nullable
    public SkillLevelData getLevelData(Integer level) {
        Integer key = getLevelDataMap().ceilingKey(level);  // 获取 ≥level 的最小Key
        return key != null ? getLevelDataMap().get(key) : null;
    }


    private boolean isDouble(String str){
        try {
            Double.parseDouble(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }


}
