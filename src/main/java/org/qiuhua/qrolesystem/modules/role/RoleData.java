package org.qiuhua.qrolesystem.modules.role;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.qiuhua.qrolesystem.Main;
import org.qiuhua.qrolesystem.api.event.RoleEquipUpdateEvent;
import org.qiuhua.qrolesystem.api.event.RoleLevelUpEvent;
import org.qiuhua.qrolesystem.api.event.RoleSkillCooldownEvent;
import org.qiuhua.qrolesystem.api.event.RoleAddExpEvent;
import org.qiuhua.qrolesystem.file.FileManager;
import org.qiuhua.qrolesystem.file.PluginConfig;
import org.qiuhua.qrolesystem.file.config.MessageConfig;
import org.qiuhua.qrolesystem.hook.attributesystem.AttributeParser;
import org.qiuhua.qrolesystem.modules.AttributesData;
import org.qiuhua.qrolesystem.modules.buff.BuffData;
import org.qiuhua.qrolesystem.modules.custombar.CustomBarData;
import org.qiuhua.qrolesystem.modules.skill.RoleSkillData;
import org.qiuhua.qrolesystem.modules.state.HealthState;
import org.qiuhua.qrolesystem.modules.state.UnlockedState;
import org.qiuhua.qrolesystem.modules.state.UseState;
import org.qiuhua.qrolesystem.modules.suit.Suit;
import org.qiuhua.qrolesystem.modules.triggers.*;
import org.qiuhua.qrolesystem.modules.ui.RoleSystemUiHandler;
import org.qiuhua.qrolesystem.playerdata.PlayerData;
import org.qiuhua.qrolesystem.playerdata.PlayerDataManager;
import org.qiuhua.qrolesystem.utils.StringTool;

import javax.annotation.Nullable;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class RoleData {

    private final Player player;


    /**
     * 角色的id
     */
    @Getter
    private final String roleId;

    /**
     * 配置文件
     */
    @Getter
    private final FileConfiguration config;

    /**
     * 角色是否非op不可见
     */
    @Getter
    private final Boolean hide;

    /**
     * 角色是否处于测试模式
     */
    @Getter
    private final Boolean testModel;

    /**
     * 经验的追踪列表
     */
    @Getter
    private final List<String> expTraceList = new ArrayList<>();

    /**
     * 每个等级的经验数据
     */
    @Getter
    private final NavigableMap<Integer, RoleLevelExpData> levelExpDataMap = new TreeMap<>();

    /**
     * 存储了当前角色自身提供的属性数据
     */
    @Getter
    private final Map<String, AttributesData> attributesDataMap = new HashMap<>();


    /**
     * 自定义数据包
     */
    private final Map<String, Object> packet = new HashMap<>();


    /**
     * 解锁状态 所有角色默认是未解锁
     */
    @Getter
    @Setter
    private UnlockedState unlockedState = UnlockedState.NotUnlocked;

    /**
     * 使用状态 默认未使用
     */
    @Getter
    @Setter
    private UseState useState = UseState.Rest;

    /**
     * 存活状态 默认存活
     */
    @Getter
    @Setter
    private HealthState healthState = HealthState.Alive;


    /**
     * 最大血量血量
     */
    @Getter
    @Setter
    private Double maxHealth = PluginConfig.attribute.getBaseHealth();

    /**
     * 当前血量
     */
    @Setter
    @Getter
    private Double currentHealth = PluginConfig.attribute.getBaseHealth();

    /**
     * 当装备槽位对照表 key是槽位id value是这个槽位的存储对象
     * 武器栏位 ax的额外槽位id  QRoleSystemArmsSlot
     * 其他饰品栏位 ax的额外槽位id  QRoleSystemArmsOther0 结尾的数字代表他是第几个栏位信息
     */
    @Getter
    private final ConcurrentHashMap<String, SlotData> equipMap = new ConcurrentHashMap<>();

    /**
     * 玩家的当前等级
     */
    @Getter
    @Setter
    private Integer level;
    /**
     * 当前经验值
     */
    @Getter
    @Setter
    private Integer exp;

    /**
     * 升到下一级需要的经验值
     */
    @Getter
    private Integer expMax;

    /**
     * 当前角色属性合集的map
     */
    @Getter
    private final ConcurrentHashMap<String, String> roleAttributesMap = new ConcurrentHashMap<>();


    /**
     * 当前角色的套装数据
     * key=套装名称 value=数量
     */
    @Getter
    private final ConcurrentHashMap<String, Integer> equipSuit = new ConcurrentHashMap<>();

    /**
     * 自定义机制条
     */
    @Getter
    private final Map<String, CustomBarData> customBarDataMap = new HashMap<>();

    /**
     * 切换角色时的触发列表
     */
    @Getter
    private final List<ITriggers> switchTriggersList = new ArrayList<>();

    /**
     * ax按键的触发列表 key是按键id
     */
    @Getter
    private final List<ITriggers> buttonTriggersList = new ArrayList<>();

    /**
     * 定时任务的触发列表
     */
    @Getter
    private final List<ITriggers> taskTriggersList = new ArrayList<>();

    /**
     * 蓄力弓触发列表
     */
    @Getter
    private final List<ITriggers> drawBowTriggersList = new ArrayList<>();


    /**
     * 当前角色的技能列表 key是技能名称 value是角色技能数据
     */
    @Getter
    private final ConcurrentHashMap<String, RoleSkillData> skillMap = new ConcurrentHashMap<>();

    /**
     * 玩家升级技能用的点数
     */
    @Getter
    @Setter
    private Integer skillPoints;


    /**
     * 当前角色的buff列表
     */
    @Getter
    private final ConcurrentHashMap<String, BuffData> buffList = new ConcurrentHashMap<>();

    public RoleData(Player player, String roleId, FileConfiguration config){
        this.config = config;
        this.player = player;
        this.roleId = roleId;
        this.hide = config.getBoolean("Hide", false);
        this.testModel = config.getBoolean("TestModel", false);
        this.skillPoints = config.getInt("SkillPoints", 0);
        //加载trace
        this.expTraceList.addAll(config.getStringList("Level.trace"));

        //加载levelExpDataMap
        //初始化等级
        this.level = config.getInt("Level.base", 1);
        ConfigurationSection levelSection = config.getConfigurationSection("Level.key");
        for(String key : levelSection.getKeys(false)){
            Integer level = Integer.parseInt(key);
            RoleLevelExpData roleLevelExpData = new RoleLevelExpData(levelSection.getConfigurationSection(key), level, this);
            levelExpDataMap.put(level, roleLevelExpData);
        }
        //获取当前等级数据
        RoleLevelExpData levelData  = getLevelExpData(level);
        //初始化等级信息
        this.exp = 0;
        this.expMax = levelData != null ? levelData.getExp() : 0;


        //初始化槽位信息加载equipMap
        //先加载饰品栏位
        ConfigurationSection otherSection = config.getConfigurationSection("Equip.other");
        for(String key : otherSection.getKeys(false)){
            int id = Integer.parseInt(key);
            String slotId = "QRoleSystemOther_" + id;
            SlotData slotData = new SlotData(otherSection.getConfigurationSection(key), slotId);
            equipMap.put(slotId, slotData);
        }
        //加载主手栏位
        ConfigurationSection mainHandSection = config.getConfigurationSection("Equip.mainHand");
        if(mainHandSection != null){
            SlotData slotData = new SlotData(mainHandSection, "QRoleSystemMainHand");
            equipMap.put("QRoleSystemMainHand", slotData);
        }
        //加载副手栏位
        ConfigurationSection offHandSection = config.getConfigurationSection("Equip.offHand");
        if(offHandSection != null){
            SlotData slotData = new SlotData(offHandSection, "QRoleSystemOffHand");
            equipMap.put("QRoleSystemOffHand", slotData);
        }

        //加载自定义机制条
        ConfigurationSection customBarSection = config.getConfigurationSection("CustomBar");
        for(String key : customBarSection.getKeys(false)){
            ConfigurationSection customBarConfig = customBarSection.getConfigurationSection(key);
            customBarDataMap.put(key, new CustomBarData(key, customBarConfig, this));
        }

        //加载触发器
        List<Map<?,?>> triggersList = config.getMapList("Triggers");
        triggersList.forEach(map -> {
            String type = (String) map.get("type");
            if(type != null && !type.isEmpty()){
                switch (type){
                    case "switch":
                        SwitchTriggers switchTriggers = new SwitchTriggers(type, map, this);
                        switchTriggersList.add(switchTriggers);
                        break;
                    case "button":
                        ButtonTriggers buttonTriggers = new ButtonTriggers(type, map, this);
                        buttonTriggersList.add(buttonTriggers);
                        break;
                    case "task":
                        TaskTriggers taskTriggers = new TaskTriggers(type, map, this);
                        taskTriggersList.add(taskTriggers);
                        break;
                    case "drawbow":
                        DrawBowTriggers drawBowTriggers = new DrawBowTriggers(type, map, this);
                        drawBowTriggersList.add(drawBowTriggers);
                        break;
                }
            }
        });

        //加载技能列表
        config.getStringList("Skills").forEach(s -> {
            FileConfiguration fileConfiguration = FileManager.skillFileConfiguration.get(s);

            if(fileConfiguration != null){
                skillMap.put(s, new RoleSkillData(s, fileConfiguration, this));
            }
        });

        //处理自定义数据包
        ConfigurationSection packetSection = config.getConfigurationSection("Packet");
        if(packetSection != null){
            for (String key : packetSection.getKeys(false)) {
                packet.put(key, packetSection.get(key));
            }
        }




        //初始化属性数据
        ConfigurationSection attributesSection = config.getConfigurationSection("Attributes");
        if(attributesSection != null){
            for(String key : attributesSection.getKeys(false)){
                AttributesData attributesData = new AttributesData(key, attributesSection.getConfigurationSection(key));
                attributesDataMap.put(key, attributesData);
            }
        }

        Main.log("成功加载角色 " + roleId);
        Main.log("加载槽位数据 " + equipMap.size() + " 个");
        Main.log("加载机制条数据 " + customBarDataMap.size() + " 个");
        Main.log("加载技能数据 " + skillMap.size() + " 个");
        Main.log("加载触发器数据 " + (switchTriggersList.size() + buttonTriggersList.size() + taskTriggersList.size() + drawBowTriggersList.size()) + " 个");
        Main.log("加载等级数据 " + levelExpDataMap.size() + " 个");
        Main.log("加载属性数据 " + attributesDataMap.size() + " 个");
        Main.log("加载自定义数据包 " + packet.size() + " 个");


    }


    /**
     * 获取技能等级map key是技能名称 value是技能等级
     * @return
     */
    public Map<String, Integer> getSkillLevelMap(){
        Map<String, Integer> map = new HashMap<>();
        skillMap.forEach((s, roleSkillData) -> {
            map.put(s, roleSkillData.getLevel());
        });

        return map;
    }


    /**
     * 给指定技能设置冷却时间
     * @param skillID
     * @param value
     */
    public void setSkillCooldownTime(String skillID ,Double value){
        RoleSkillData roleSkillData = skillMap.get(skillID);
        if(roleSkillData == null) return;
        RoleSkillCooldownEvent roleSkillCooldownEvent = new RoleSkillCooldownEvent(player, this, roleSkillData, value);
        Bukkit.getServer().getPluginManager().callEvent(roleSkillCooldownEvent);
        if(roleSkillCooldownEvent.isCancelled()) return;
        roleSkillData.setCooldownTime(value);

    }


    /**
     * 向指定槽位添加一个物品
     * @param itemStack
     * @param slot
     * @return 是否添加成功
     */
    public Boolean putEquipItem(ItemStack itemStack, String slot){
        //如果角色未解锁
        if(unlockedState == UnlockedState.NotUnlocked){
            MessageConfig.sendMessage(player, RoleSystemUiHandler.arcartXUI, PluginConfig.messageConfig.getRoleNotUnlocked());
            return false;
        }
        SlotData slotData = equipMap.get(slot);
        //如果槽位数据为空 或者角色未解锁 或者是测试角色 就返回false
        if(slotData == null || unlockedState == UnlockedState.NotUnlocked || testModel) return false;
        if(slotData.checkCondition(player) && slotData.checkItem(itemStack)){
            RoleEquipUpdateEvent roleEquipUpdateEvent = new RoleEquipUpdateEvent(player, this, slotData, itemStack, true);
            Bukkit.getServer().getPluginManager().callEvent(roleEquipUpdateEvent);
            if(!roleEquipUpdateEvent.isCancelled()){
                slotData.putItemStack(itemStack);
                updateAttributesInfo();
                return true;
            }
        }
        MessageConfig.sendMessage(player, RoleSystemUiHandler.arcartXUI, PluginConfig.messageConfig.getRoleEquip());
        return false;
    }

    /**
     * 在指定槽位上拿取物品
     * @param slot
     * @return 返回拿取的物品 可能为null
     */
    @Nullable
    public ItemStack takeEquipItem(String slot){
        //如果角色未解锁
        if(unlockedState == UnlockedState.NotUnlocked){
            MessageConfig.sendMessage(player, RoleSystemUiHandler.arcartXUI, PluginConfig.messageConfig.getRoleNotUnlocked());
            return null;
        }
        SlotData slotData = equipMap.get(slot);
        //如果槽位数据为空 或者角色未解锁 或者是测试角色 就返回null
        if(slotData == null || unlockedState == UnlockedState.NotUnlocked || testModel) return null;
        ItemStack itemStack = slotData.getItemStack();
        RoleEquipUpdateEvent roleEquipUpdateEvent = new RoleEquipUpdateEvent(player, this, slotData, itemStack, false);
        Bukkit.getServer().getPluginManager().callEvent(roleEquipUpdateEvent);
        if(!roleEquipUpdateEvent.isCancelled()){
            ItemStack itemStack1 =  slotData.takeItemStack();
            updateAttributesInfo();
            return itemStack1;
        }
        return null;
    }



    /**
     * 将全部物品中的属性序列化成属性键对值
     * 例如 key=生命值:   value=10  同属性名称的会叠加
     * 统计套装信息
     */
    public void updateAttributesInfo(){
        Bukkit.getScheduler().runTaskAsynchronously(Main.plugin, ()-> {
            //统计装备属性
            List<String> lore = new ArrayList<>();
            equipMap.forEach((s, slotData) -> {
                ItemStack itemStack = slotData.getItemStack();
                if(itemStack != null){
                    List<String> loreList = Objects.requireNonNull(itemStack.getItemMeta()).getLore();
                    if(loreList != null && !loreList.isEmpty()){
                        lore.addAll(loreList);
                    };
                }
            });

            //统计套装
            equipSuit.clear();
            equipSuit.putAll(Suit.getTag(lore));

            //计算角色属性
            attributesDataMap.forEach((s, attributesData) -> {
                lore.add(attributesData.getStringResult(level));
            });
            //计算套装属性
            equipSuit.forEach((suitKey, value) -> {
                lore.addAll(Suit.getSuitAttribute(suitKey, value));
            });

            //计算技能等级
            Map<String, Integer> skillLevelMap = AttributeParser.extractSkillLevel(lore, skillMap.keySet().stream().toList());
            skillMap.forEach((skillId,roleSkillData) -> {
                roleSkillData.setExtraLevel(0);
                Integer level = skillLevelMap.get(skillId);
                if(level != null && roleSkillData.getLevel() != 0){
                    roleSkillData.setExtraLevel(level);
                }
            });


            roleAttributesMap.clear();
            roleAttributesMap.putAll(AttributeParser.extractAttributes(lore));

            Main.log("角色 " + roleId + " 当前统计的属性: " + roleAttributesMap);
            Main.log("角色 " + roleId + " 当前统计的套装: " + equipSuit);
            Main.log("角色 " + roleId + " 当前统计的额外技能等级: " + skillLevelMap);
        });



    }


    /**
     * 恢复指定机制条
     * @param key
     * @param value
     */
    public void recoverCustomBar(String key, Double value){
        CustomBarData customBarData = customBarDataMap.get(key);
        if (customBarData != null){
            customBarData.recoverValue(player, value);
        }
    }



    /**
     * 使用指定玩家来解析自定义包中的变量
     * 这里有一个特殊处理机制 如果有个包的key是info的话 他会进行内部占位符解析
     * 解析的字符如下   对于属性则是 {属性ID} 将解析成属性值
     *  {level} 角色当前等级
     *  {levelMax} 角色最大等级
     *  {levelExp} 当前升级需要的经验
     *  {levelExpMax} 当前升级需要的最大经验
     *  {health} 当前角色生命值
     *  {healthMax} 当前角色最大生命值
     *  {unlockedState} 角色的解锁状态
     *  {useState} 角色的使用状态
     *  {healthState} 角色的健康状态
     *  {testModel} 是否是测试模式角色
     * @return
     */
    public Map<String, Object> getPacket(){
        Map<String, Object> packet = new HashMap<>(this.packet);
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
                    replacements.put("{levelMax}", levelExpDataMap.lastKey().toString());
                    replacements.put("{levelExp}", exp.toString());
                    replacements.put("{levelExpMax}", expMax.toString());
                    replacements.put("{health}", currentHealth.toString());
                    replacements.put("{healthMax}", maxHealth.toString());
                    replacements.put("{unlockedState}", unlockedState.toString());
                    replacements.put("{useState}", useState.toString());
                    replacements.put("{healthState}", healthState.toString());
                    replacements.put("{testModel}", testModel.toString());
                    replacements.put("{skillPoints}", skillPoints.toString());
                    //获取替换完占位符的结果
                    list = StringTool.replacePlaceholders(list, replacements);
                }
                packet.put(key, list);
            }else {
                packet.put(key, StringTool.papiString(player, value.toString()));
            }
        }
        return packet;
    }


    /**
     * 获取 ≥level 的最小等级数据（如level=5，{3:A,6:B}返回B）
     * @param level 目标等级（必须 ≥1）
     * @return 对应的LevelExpData，若无更高等级则返回null
     */
    @Nullable
    public RoleLevelExpData getLevelExpData(Integer level) {
        Integer key = levelExpDataMap.ceilingKey(level);  // 获取 ≥level 的最小Key
        return key != null ? levelExpDataMap.get(key) : null;
    }


    /**
     * 添加经验值并处理升级逻辑 会检查经验追踪
     * @param amount 要添加的经验值
     * @param trace 经验来源标签
     * @return 是否升级成功
     */
    public boolean addExp(int amount, String trace){
        //如果角色未解锁
        if(unlockedState == UnlockedState.NotUnlocked){
            return false;
        }
        if(testModel) return false;
        if(!expTraceList.contains(trace)) return false;
        if(amount <= 0) return false;
        //防止整数溢出
        long newExp = (long)this.exp + amount;
        if(newExp > Integer.MAX_VALUE) {
            this.exp = Integer.MAX_VALUE;
        } else {
            this.exp = (int)newExp;
        }
        if(checkLevelUp()){
            updateAttributesInfo();
            //如果升级后玩家在使用这个角色 那就要更新属性
            PlayerData playerData = PlayerDataManager.getPlayerData(player);
            if(playerData.getUseRoleData() == this){
                playerData.addRoleAttributeData(playerData.getUseRoleData());
            }
            return true;
        }
        return false;
    }

    /**
     * 添加经验值并处理升级逻辑 不检查经验追踪
     * @param amount 要添加的经验值
     * @return 是否升级成功
     */
    public boolean addExp(int amount){
        //如果角色未解锁
        if(unlockedState == UnlockedState.NotUnlocked){
            return false;
        }
        if(testModel) return false;
        if(amount <= 0) return false;
        //防止整数溢出
        long newExp = (long)this.exp + amount;
        RoleAddExpEvent roleaddExpEvent = new RoleAddExpEvent(player, this, (int) newExp);
        Bukkit.getPluginManager().callEvent(roleaddExpEvent);
        if(roleaddExpEvent.isCancelled()) return false;

        if(newExp > Integer.MAX_VALUE) {
            this.exp = Integer.MAX_VALUE;
        } else {
            this.exp = (int)newExp;
        }


        if(checkLevelUp()){
            //更新属性信息
            updateAttributesInfo();
            //如果升级后玩家在使用这个角色 那就要更新属性
            PlayerData playerData = PlayerDataManager.getPlayerData(player);
            if(playerData.getUseRoleData() == this){
                playerData.addRoleAttributeData(playerData.getUseRoleData());
            }
            return true;
        }
        return false;
    }


    /**
     * 升级一个指定技能
     * @param skillId
     * @return
     */
    public boolean upSkillLevel(String skillId){
        //如果角色未解锁
        if(unlockedState == UnlockedState.NotUnlocked){
            MessageConfig.sendMessage(player, RoleSystemUiHandler.arcartXUI, PluginConfig.messageConfig.getRoleNotUnlocked());
            return false;
        }
        RoleSkillData roleSkillData = skillMap.get(skillId);
        if(roleSkillData == null) return false;
        return roleSkillData.upSkillLevel(player);
    }


    /**
     * 降级一个指定技能
     * @param skillId
     * @return
     */
    public boolean reduceSkillLevel(String skillId){
        //如果角色未解锁
        if(unlockedState == UnlockedState.NotUnlocked){
            MessageConfig.sendMessage(player, RoleSystemUiHandler.arcartXUI, PluginConfig.messageConfig.getRoleNotUnlocked());
            return false;
        }
        RoleSkillData roleSkillData = skillMap.get(skillId);
        if(roleSkillData == null) return false;
        return roleSkillData.reduceSkillLevel(player);
    }




    /**
     * 检查并执行升级
     */
    private boolean checkLevelUp() {
        boolean leveledUp = false;
        while(canLevelUp()) {
            if(!performLevelUp()) break;
            leveledUp = true;
        }
        return leveledUp;
    }

    /**
     * 检查是否可以升级
     */
    private boolean canLevelUp() {
        RoleLevelExpData currentData = getLevelExpData(level);
        if(currentData == null) return false;

        return getLevelExpData(level + 1) != null      // 存在下一级
                && exp >= currentData.getExp()          // 经验足够
                && currentData.checkCondition(player);  // 条件满足
    }

    /**
     * 执行升级逻辑
     */
    private boolean performLevelUp() {
        RoleLevelExpData currentData = getLevelExpData(level);
        if (currentData == null || exp < currentData.getExp()) {
            return false;
        }

        //保存旧等级用于事件
        int oldLevel = this.level;
        int newLevel = this.level + 1;
        //触发事件
        RoleLevelUpEvent roleLevelUpEvent = new RoleLevelUpEvent(player, this, oldLevel, newLevel);
        Bukkit.getServer().getPluginManager().callEvent(roleLevelUpEvent);
        //如果事件被取消 那就不升级了
        if(roleLevelUpEvent.isCancelled()) return false;


        // 扣除经验并升级
        this.exp -= currentData.getExp();
        this.level++;

        // 检查是否达到最高等级
        RoleLevelExpData nextData = getLevelExpData(level+1);
        if (nextData != null) {
            // 非最高级：正常设置下一级所需经验
            this.expMax = nextData.getExp();
        } else {
            // 最高级特殊处理：exp和expMax都设为0
            this.exp = 0;
            this.expMax = 0;
            Main.log("角色 " + roleId + " 达到最高级");
        }
        currentData.runActions(player);
        Main.log("角色 " + roleId + " 升级成功 经验值: " + exp + "/" + expMax + " | 当前等级 " + level);
        return true;
    }

}
