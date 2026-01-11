package org.qiuhua.qrolesystem.playerdata;

import com.sun.source.tree.IfTree;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;
import org.qiuhua.qrolesystem.Main;
import org.qiuhua.qrolesystem.api.event.RoleCustomBarRecoverEvents;
import org.qiuhua.qrolesystem.api.event.RoleSwitchAfterEvents;
import org.qiuhua.qrolesystem.api.event.RoleSwitchBeforeEvents;
import org.qiuhua.qrolesystem.api.event.UseRoleListUpdateEvents;
import org.qiuhua.qrolesystem.file.FileManager;
import org.qiuhua.qrolesystem.file.PluginConfig;
import org.qiuhua.qrolesystem.file.config.MessageConfig;
import org.qiuhua.qrolesystem.hook.AttributeHook;
import org.qiuhua.qrolesystem.modules.buff.BuffData;
import org.qiuhua.qrolesystem.modules.buff.BuffManager;
import org.qiuhua.qrolesystem.modules.custombar.CustomBarData;
import org.qiuhua.qrolesystem.modules.role.RoleData;
import org.qiuhua.qrolesystem.modules.skill.RoleSkillData;
import org.qiuhua.qrolesystem.modules.state.HealthState;
import org.qiuhua.qrolesystem.modules.state.UnlockedState;
import org.qiuhua.qrolesystem.modules.state.UseState;
import org.qiuhua.qrolesystem.modules.suit.Suit;
import org.qiuhua.qrolesystem.modules.ui.RoleSystemUiHandler;

import javax.annotation.Nullable;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class PlayerData {

    /**
     * 数据所属的对象
     */
    @Getter
    private final Player player;

    /**
     * 数据是否解锁 只有sql加载完成才解锁
     * 未解锁前所有数据可以访问 但无法修改
     */
    @Getter
    @Setter
    private Boolean isUnlocked = false;

    /**
     * 玩家全部角色的数据 包含解锁/未解锁/试用
     */
    @Getter
    private final LinkedHashMap<String, RoleData> roleDataMap = new LinkedHashMap<>();

    /**
     * 当前查看的角色信息
     */
    @Getter
    @Setter
    private String currentLookRoleId = null;

    /**
     * 当前玩家查看的玩家数据 可以辨别是不是看自己的
     */
    @Getter
    @Setter
    @Nullable
    private PlayerData targetPlayerData = null;


    /**
     * 当前已经上场的角色列表
     */
    @Getter
    private final CopyOnWriteArrayList<RoleData> useRoleDataList = new CopyOnWriteArrayList<>();

    /**
     * 玩家当前使用的角色
     */
    @Setter
    @Getter
    private RoleData useRoleData = null;

    /**
     * 切换的间隔
     */
    @Setter
    private Long switchTime = 0L;

    /**
     * 玩家当前的异步任务列表
     */
    @Getter
    private final ConcurrentHashMap<String, BukkitTask> asyncTasks = new ConcurrentHashMap<>();

    /**
     * 固定每0.25秒执行一次的任务
     */
    @Getter
    private final BukkitTask scheduledTask = Bukkit.getScheduler().runTaskTimerAsynchronously(Main.plugin, this::scheduledTask, 5L, 5L);


    /**
     * 玩家主要buff列表 全局buff 针对玩家本身生效 适用于全部角色
     */
    @Getter
    private final ConcurrentHashMap<String, BuffData> globalBuffList = new ConcurrentHashMap<>();



    public PlayerData(Player player){
        Main.log("开始加载玩家角色数据");
        this.player = player;
        FileManager.roleFileConfiguration.forEach((roleId, fileConfiguration) -> {
            //如果角色开启了隐藏 并且玩家不是op
            if(fileConfiguration.getBoolean("Hide", false) && !player.isOp()){
                return;
            }
            RoleData roleData = new RoleData(player, roleId, fileConfiguration);
            roleDataMap.put(roleId, roleData);
            if(player.hasPermission("rolesystem." + roleId)){
                roleData.setUnlockedState(UnlockedState.Unlocked);
            }
        });

    }


    /**
     * 将这个角色添加进使用列队中
     * @param roleId
     */
    public void addUseRole(String roleId){
        RoleData roleData = roleDataMap.get(roleId);
        if(roleData == null || useRoleDataList.contains(roleData)) return;
        if(roleData.getUnlockedState() == UnlockedState.NotUnlocked){
            Main.log(player.getName() + " 角色 " + roleId + " 未解锁");
            MessageConfig.sendMessage(player, RoleSystemUiHandler.arcartXUI, PluginConfig.messageConfig.getRoleNotUnlocked());
            return;
        }
        //使用列表不大于使用上限 并且使用上限不是1
        if(useRoleDataList.size() >= PluginConfig.roleSystem.getMaxPerson() && PluginConfig.roleSystem.getMaxPerson() != 1){
            MessageConfig.sendMessage(player, RoleSystemUiHandler.arcartXUI, PluginConfig.messageConfig.getRoleUseMax());
            Main.log(player.getName() + " 使用列表达到上限");
            return;
        }
        UseRoleListUpdateEvents useRoleListUpdateEvents = new UseRoleListUpdateEvents(player, roleData);
        Bukkit.getServer().getPluginManager().callEvent(useRoleListUpdateEvents);
        if(!useRoleListUpdateEvents.isCancelled()){
            useRoleDataList.add(roleData);
            roleData.setUseState(UseState.Activate);
            //如果玩家当前没有角色 那就切换到这个使用的角色
            if(useRoleData == null){
                switchRole(roleData.getRoleId());
            } else if (PluginConfig.roleSystem.getMaxPerson() == 1) {
                //如果使用列表是1 那先删除掉旧了 在切换到新的
                String oldRoleId = useRoleData.getRoleId();
                removeUseRole(oldRoleId);
                switchRole(roleData.getRoleId());
            }
            MessageConfig.sendMessage(player, RoleSystemUiHandler.arcartXUI, PluginConfig.messageConfig.getRoleUse());
            Main.log(player.getName() + " 角色 " + roleId + " 添加进使用列表");
        }
    }


    /**
     * 在队伍列表移除角色
     * @param roleId 角色名称
     */
    public void removeUseRole(String roleId){
        RoleData roleData = roleDataMap.get(roleId);
        if(roleData == null || !useRoleDataList.contains(roleData)) return;
        if(useRoleDataList.size() == 1){
            MessageConfig.sendMessage(player, RoleSystemUiHandler.arcartXUI, PluginConfig.messageConfig.getRoleQuitLast());
            Main.log(player.getName() + " 不能移除最后一个使用角色");
            return;
        }
        UseRoleListUpdateEvents useRoleListUpdateEvents = new UseRoleListUpdateEvents(player, roleData);
        Bukkit.getServer().getPluginManager().callEvent(useRoleListUpdateEvents);
        if(!useRoleListUpdateEvents.isCancelled()){
            useRoleDataList.remove(roleData);
            roleData.setUseState(UseState.Rest);
            //如果要移除的角色是玩家在使用的 那就切换到剩余的第一个角色
            if(roleData == useRoleData){
                switchRole(useRoleDataList.get(0).getRoleId());
            }
            MessageConfig.sendMessage(player, RoleSystemUiHandler.arcartXUI, PluginConfig.messageConfig.getRoleQuit());
            Main.log(player.getName() + " 角色 " + roleId + " 移除使用列表");
        }
    }


    /**
     * 切换到指定位置的角色 0是第一个
     * @param i
     * @return
     */
    public Boolean switchRole(Integer i){
        if(useRoleDataList.size() <= i) return false;
        String roleId = useRoleDataList.get(i).getRoleId();
        return switchRole(roleId);
    }


    /**
     * 切换到使用列表内指定的角色
     * 死亡的角色无法切换
     * @param roleId
     * @return
     */
    public Boolean switchRole(String roleId){
        RoleData roleData = roleDataMap.get(roleId);
        if(roleData == null || !useRoleDataList.contains(roleData)) return false;
        if(roleData.getHealthState() == HealthState.Death){
            Main.log(player.getName() + " 角色 " + roleId + " 已死亡无法切换");
            return false;
        }
        if(useRoleData == roleData) return false;

        long startTime = System.currentTimeMillis();  //获取时间
        //如果切换时间大于当前时间 就是还不能切换
        if(switchTime > startTime){
            return false;
        }

        //切换前事件
        RoleSwitchBeforeEvents roleSwitchBeforeEvents = new RoleSwitchBeforeEvents(player, roleData, useRoleData);
        Bukkit.getServer().getPluginManager().callEvent(roleSwitchBeforeEvents);
        if(roleSwitchBeforeEvents.isCancelled()) return false;

        // 计算下次切换的时间
        switchTime = startTime + PluginConfig.roleSystem.getSwitchInterval();
        //清空异步任务
        clearAsyncTasks();

        //切换前角色操作
        RoleData before = null;
        if(useRoleData != null && useRoleDataList.contains(roleData)){
            before = useRoleData;
            //触发切换前的技能
            RoleData finalBefore = before;
            finalBefore.getSwitchTriggersList().forEach(switchTrigger -> {
                if(switchTrigger.getValue().equals("before")){
                    switchTrigger.castSkill(player, finalBefore);
                }
            });

            //记录血量
            recordRoleHealth(before);
            //卸载角色属性
            AttributeHook.attribute.removeAttribute(player, "RoleSystem_Role");
            //清理全部buff
            BuffManager.clearBuff(player, before.getRoleId());
            Main.log(player.getName() + " 已卸载角色 " + before.getRoleId() + " 属性");

        }
        Main.log(player.getName() + " 角色切换 " +
                (useRoleData != null ? useRoleData.getRoleId() : "null") +
                " -> " + roleId);

        useRoleData = roleData;
        //切换后角色操作
        //触发属性添加
        addRoleAttributeData(roleData);
        //添加buff
        roleData.getBuffList().forEach((buffId, buffData) -> {
            AttributeHook.attribute.addLoreAttribute(player, buffData.getBuffAttribute(), "RoleSystem_Buff_" + buffId);
        });;

        //触发切换后的技能
        roleData.getSwitchTriggersList().forEach(switchTrigger -> {
            if(switchTrigger.getValue().equals("after")){
                switchTrigger.castSkill(player, roleData);
            }
        });
        //激活定时任务


        //切换角色后事件
        RoleSwitchAfterEvents roleSwitchAfterEvents = new RoleSwitchAfterEvents(player, roleData, before);
        Bukkit.getServer().getPluginManager().callEvent(roleSwitchAfterEvents);
        //更新一次属性
        AttributeHook.attribute.update(player);
        //还原血量
        recoverRoleHealth(roleData);

        return true;
    }


    /**
     * 记录角色生命值
     * @param roleData
     */
    public void recordRoleHealth(RoleData roleData){
        if(roleData == null) return;
        //获取最大生命值
        Double maxHealth;
        //获取玩家当前生命值
        double health = player.getHealth();
        health = Math.round(health * 10) / 10.0;
        //获取玩家属性的最大生命值
        maxHealth = AttributeHook.attribute.getAttribute(player, PluginConfig.attribute.getBaseHealthKey());
        if(maxHealth != null){
            roleData.setCurrentHealth(health);
            roleData.setMaxHealth(maxHealth);
            Main.log(player.getName() + " 角色 " + roleData.getRoleId() + " 记录当前生命值 " + health);
            Main.log(player.getName() + " 角色 " + roleData.getRoleId() + " 记录当前最大生命值 " + maxHealth);
        }else {
            Main.log(player.getName() + " 角色 " + roleData.getRoleId() + " 记录生命值出错");
        }

    }


    /**
     * 恢复当前角色记录的生命值
     * @param roleData
     */
    public void recoverRoleHealth(RoleData roleData){
        if(roleData == null) return;
        //获取最大血量
        Double maxHealth = null;
        //获取应该恢复的血量
        Double health = null;

        //回复到角色记录的血量
        health = roleData.getCurrentHealth();
        //获取玩家属性的最大生命值 这里有可能是null
        maxHealth = AttributeHook.attribute.getAttribute(player, PluginConfig.attribute.getBaseHealthKey());
        //如果最大血量是null 那就延迟1tick在操作
        if(maxHealth == null){
            Bukkit.getScheduler().runTaskLater(Main.plugin, new Runnable() {
                @Override
                public void run() {
                    Main.log(player.getName() + " 角色 " + roleData.getRoleId() + " 恢复生命值出错 尝试重试");
                    recordRoleHealth(roleData);
                }
            },1L);
            return;
        }
        //重新记录一下最大血量
        roleData.setMaxHealth(maxHealth);
        //如果要恢复的血量大于最大血量 那回复血量等于最大血量
        if(health >= maxHealth){
            health = maxHealth;
        }
        Main.log(player.getName() + " 角色 " + roleData.getRoleId() + " 当前最大生命值 " + maxHealth);
        Main.log(player.getName() + " 角色 " + roleData.getRoleId() + " 恢复当前生命值 " + health);
        player.setHealth(health);
    }




    /**
     * 给玩家添加角色的属性
     */
    public void addRoleAttributeData(RoleData roleData){
        if(roleData == null) return;
        //统计装备属性
        List<String> lore = new ArrayList<>();
        roleData.getEquipMap().forEach((s, slotData) -> {
            ItemStack itemStack = slotData.getItemStack();
            if(itemStack != null){
                List<String> loreList = Objects.requireNonNull(itemStack.getItemMeta()).getLore();
                if(loreList != null && !loreList.isEmpty()){
                    lore.addAll(loreList);
                };
            }
        });
        //计算角色属性
        roleData.getAttributesDataMap().forEach((s, attributesData) -> {
            lore.add(attributesData.getStringResult(roleData.getLevel()));
        });
        //计算套装属性
        roleData.getEquipSuit().forEach((suitKey, value) -> {
            lore.addAll(Suit.getSuitAttribute(suitKey, value));
        });
        //lore.addAll(roleData.getAttributesInfoLoreList());
        AttributeHook.attribute.addLoreAttribute(player, lore, "RoleSystem_Role");
    }







    /**
     * 每秒运行一次的定时任务
     * 用于处理各种事情
     * 检查每个角色的机制条
     */
    private void scheduledTask(){
        updateAllUseRoleData();
    }


    /**
     * 处理全部角色的机制
     * 处理机制条
     */
    private void updateAllUseRoleData(){
        useRoleDataList.forEach(roleData -> {
            recoverCustomBar(roleData.getCustomBarDataMap(), roleData);
            skillCooldown(roleData.getSkillMap());
        });

    }



    /**
     * 处理机制条
     */
    private void recoverCustomBar(Map<String, CustomBarData> customBarDataMap, RoleData roleData){
        customBarDataMap.values().forEach(customBarData -> {
            //角色是当前角色 或者这个机制条可以后台恢复
            if(customBarData.getBackstage() || roleData == this.useRoleData){
                Bukkit.getScheduler().runTask(Main.plugin, ()->{
                    customBarData.recoverValue(player);
                });
            }
        });
    }

    /**
     * 处理技能冷却
     */
    private void skillCooldown(Map<String, RoleSkillData> skillDataMap){
        skillDataMap.forEach((skillId,roleSkillData) -> {
            if(roleSkillData.getCooldownTime() == null) return;
            roleSkillData.setCooldownTime(roleSkillData.getCooldownTime()-0.25);
            if(roleSkillData.getCooldownTime() <= 0){
                roleSkillData.setCooldownTime(null);
                Bukkit.getScheduler().runTask(Main.plugin, ()->{
                    roleSkillData.getSkillData().getFinallyMechanicsList().forEach(skillMechanics -> {
                        skillMechanics.cast(player);
                    });
                });
                Main.log("技能 " + skillId + " 冷却完成 ");
            }else {
                Main.log("技能 " + skillId + " 剩余冷却时间 " + roleSkillData.getCooldownTime());
            }
        });
    }

    /**
     * 给指定角色添加经验
     * @param roleId
     * @param exp
     * @param trace
     */
    public void addExp(String roleId, Integer exp, String trace){
        RoleData roleData = roleDataMap.get(roleId);
        if(roleData == null) return;
        roleData.addExp(exp, trace);
    }

    /**
     * 给指定角色添加经验
     * @param roleId
     * @param exp
     */
    public void addExp(String roleId, Integer exp){
        RoleData roleData = roleDataMap.get(roleId);
        if(roleData == null) return;
        roleData.addExp(exp);
    }




    /**
     * 给指定角色添加技能点数 为负数就是扣除
     * @param roleId
     * @param points
     */
    public void addSkillPoints(String roleId, Integer points){
        RoleData roleData = roleDataMap.get(roleId);
        if(roleData == null) return;
        roleData.setSkillPoints(roleData.getSkillPoints() + points);
    }



    /**
     * 清理玩家当前的全部异步任务 必须在玩家数据清理的时候执行
     */
    public void clearAsyncTasks(){
        asyncTasks.forEach((key, value) -> {
            value.cancel();
        });
        asyncTasks.clear();
    }


    /**
     * 获取玩家当前界面在查看的角色数据 可能为null
     * @return
     */
    @Nullable
    public RoleData getCurrentLookRoleData(){
        if(currentLookRoleId == null) return null;
        return roleDataMap.get(currentLookRoleId);

    }






}
