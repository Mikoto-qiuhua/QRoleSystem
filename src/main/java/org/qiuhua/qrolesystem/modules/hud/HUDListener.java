package org.qiuhua.qrolesystem.modules.hud;



import io.lumine.mythic.bukkit.events.MythicConditionLoadEvent;
import io.lumine.mythic.bukkit.events.MythicMechanicLoadEvent;
import io.lumine.mythic.bukkit.events.MythicReloadedEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.qiuhua.qrolesystem.Main;
import org.qiuhua.qrolesystem.api.event.*;
import org.qiuhua.qrolesystem.file.PluginConfig;
import org.qiuhua.qrolesystem.hook.AttributeHook;
import org.qiuhua.qrolesystem.hook.mythicmobs.*;
import org.qiuhua.qrolesystem.listeners.DrawBowListener;
import org.qiuhua.qrolesystem.modules.buff.BuffManager;
import org.qiuhua.qrolesystem.modules.role.RoleData;
import org.qiuhua.qrolesystem.modules.skill.SkillDataManager;
import org.qiuhua.qrolesystem.playerdata.PlayerData;
import org.qiuhua.qrolesystem.playerdata.PlayerDataManager;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;


public class HUDListener implements Listener {


    public static void register() {
        if(PluginConfig.roleSystem.getHudEnable()){
            Bukkit.getPluginManager().registerEvents(new HUDListener(), Main.plugin);
            Main.plugin.getLogger().info("已启用HUD功能");
        }
    }

    /**
     * 在玩家切换角色的时候立即更新当前hud
     * @param event 事件对象
     */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onRoleSwitchAfterEvents(RoleSwitchAfterEvents event) {
        Player player = event.getPlayer();
        RoleData roleData = event.getAfter();
        //切换的角色是null那就发送一个关闭包
        if(roleData == null){
            RoleSystemHUDHandler.arcartXUI.sendPacket(player, "RoleSystemHUDClose", new HashMap<>());
            return;
        }
        RoleSystemHUDHandler.sendRoleInfo(player, roleData);
    }


    /**
     * 机制条更新事件
     * @param event
     */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onRoleCustomBarRecoverEvents(RoleCustomBarRecoverEvents event){
        Player player = event.getPlayer();
        if(event.isCancelled()) return;
        PlayerData playerData = PlayerDataManager.getPlayerData(player);
        if (event.getRoleData() == playerData.getUseRoleData()){
            Bukkit.getScheduler().runTaskAsynchronously(Main.plugin, ()->{
                Map<String, Object> packet = new HashMap<>();
                Double valueMax = event.getValueMax();
                Double value = event.getValue();
                String id = event.getCustomBarData().getId();
                packet.put("id", id);
                packet.put("valueMax", valueMax);
                packet.put("value", value);
                packet.put("roleId", event.getRoleData().getRoleId());
                RoleSystemHUDHandler.arcartXUI.sendPacket(player, "RoleSystemHUDRoleCustomBarDataInfo", packet);
            });
        }
    }

    /**
     * 机制条消耗事件
     * @param event
     */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onRoleCustomBarDeductEvents(RoleCustomBarDeductEvents event){
        Player player = event.getPlayer();
        if(event.isCancelled()) return;
        PlayerData playerData = PlayerDataManager.getPlayerData(player);
        if (event.getRoleData() == playerData.getUseRoleData()){
            Bukkit.getScheduler().runTaskAsynchronously(Main.plugin, ()->{
                Map<String, Object> packet = new HashMap<>();
                Double valueMax = event.getValueMax();
                Double value = event.getValue();
                String id = event.getCustomBarData().getId();
                packet.put("id", id);
                packet.put("valueMax", valueMax);
                packet.put("value", value);
                packet.put("roleId", event.getRoleData().getRoleId());
                RoleSystemHUDHandler.arcartXUI.sendPacket(player, "RoleSystemHUDRoleCustomBarDataInfo", packet);
            });
        }
    }



    /**
     * 经验值变动事件
     * @param event
     */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onRoleAddExpEvent(RoleAddExpEvent event){
        if(event.isCancelled()) return;
        Player player = event.getPlayer();
        PlayerData playerData = PlayerDataManager.getPlayerData(player);
        if(event.getRoleData() == playerData.getUseRoleData()){
            Bukkit.getScheduler().runTaskAsynchronously(Main.plugin, ()->{
                Map<String, Object> packet = new HashMap<>();
                packet.put("roleId", event.getRoleData().getRoleId());
                packet.put("expMax", event.getRoleData().getExpMax());
                packet.put("exp", event.getExp());
                packet.put("level", event.getRoleData().getLevel());
                packet.put("levelMax", event.getRoleData().getLevelExpDataMap().lastKey());
                RoleSystemHUDHandler.arcartXUI.sendPacket(player, "RoleSystemHUDRoleLevelInfo", packet);
            });
        }
    }


    /**
     * 升级事件 延迟才更新
     * @param event
     */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onRoleLevelUpEvent(RoleLevelUpEvent event){
        if(event.isCancelled()) return;
        Player player = event.getPlayer();
        PlayerData playerData = PlayerDataManager.getPlayerData(player);
        if(event.getRoleData() == playerData.getUseRoleData()){
            Bukkit.getScheduler().runTaskLaterAsynchronously(Main.plugin, ()->{
                if(player.isOnline()){
                    Map<String, Object> packet = new HashMap<>();
                    packet.put("roleId", event.getRoleData().getRoleId());
                    packet.put("expMax", event.getRoleData().getExpMax());
                    packet.put("exp", event.getRoleData().getExp());
                    packet.put("level", event.getRoleData().getLevel());
                    packet.put("levelMax", event.getRoleData().getLevelExpDataMap().lastKey());
                    RoleSystemHUDHandler.arcartXUI.sendPacket(player, "RoleSystemHUDRoleLevelInfo", packet);
                }
            }, 1L);
        }
    }









}
