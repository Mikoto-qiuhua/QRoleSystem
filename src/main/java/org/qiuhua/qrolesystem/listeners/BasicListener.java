package org.qiuhua.qrolesystem.listeners;



import io.lumine.mythic.bukkit.events.MythicConditionLoadEvent;
import io.lumine.mythic.bukkit.events.MythicMechanicLoadEvent;
import io.lumine.mythic.bukkit.events.MythicReloadedEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.server.ServerLoadEvent;
import org.qiuhua.qrolesystem.Main;
import org.qiuhua.qrolesystem.file.PluginConfig;
import org.qiuhua.qrolesystem.hook.AttributeHook;
import org.qiuhua.qrolesystem.hook.mythicmobs.*;
import org.qiuhua.qrolesystem.modules.buff.BuffManager;
import org.qiuhua.qrolesystem.modules.skill.SkillDataManager;
import org.qiuhua.qrolesystem.playerdata.PlayerData;
import org.qiuhua.qrolesystem.playerdata.PlayerDataManager;

import java.util.UUID;


public class BasicListener implements Listener {


    public static void register() {
        Bukkit.getPluginManager().registerEvents(new BasicListener(), Main.plugin);
    }

    /**
     * 玩家进服事件 加载数据
     * @param event 事件对象
     */
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        Bukkit.getScheduler().runTaskLaterAsynchronously(Main.plugin, ()->{
            //玩家必须在线才加载
            if(player.isOnline()){
                UUID uuid = player.getUniqueId();
                PlayerData playerData = PlayerDataManager.getPlayerData(player);
                PlayerDataManager.loadPlayerRoleData(uuid);
                playerData.setIsUnlocked(true);
                Main.log("数据库数据加载完成");
            }

        }, PluginConfig.dataConfig.getLoadDelay());
    }

    /**
     * 玩家离开服务器事件 清理玩家数据
     * @param event 事件对象
     */
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        AttributeHook.attribute.removeAttribute(player, "RoleSystem_Role");
        AttributeHook.attribute.update(player);
        Bukkit.getScheduler().runTaskAsynchronously(Main.plugin, ()->{
            PlayerDataManager.removePlayerData(player.getUniqueId());
            Main.log("为玩家 " + player.getName() + " 清理数据");
        });
        AttributeHook.attribute.update(player);
    }

    /**
     * 注册mm技能
     * @param event
     */
    @EventHandler
    public void onMythicMechanicLoad(MythicMechanicLoadEvent event){
        if(event.getMechanicName().equalsIgnoreCase("RoleSystemAddBuff"))	{
            event.register(new RoleSystemAddBuffMechanic(event.getConfig()));
        }
        if(event.getMechanicName().equalsIgnoreCase("RoleSystemRemoveBuff"))	{
            event.register(new RoleSystemRemoveBuffMechanic(event.getConfig()));
        }
        if(event.getMechanicName().equalsIgnoreCase("RoleRecoverCustomBar"))	{
            event.register(new RoleRecoverCustomBarMechanic(event.getConfig()));
        }
        if(event.getMechanicName().equalsIgnoreCase("AXEffect")){
            event.register(new AXEffectPositionMechanic(event.getConfig()));
        }
        if(event.getMechanicName().equalsIgnoreCase("RoleSkillCooldown")){
            event.register(new SkillCooldownTimeMechanic(event.getConfig()));
        }

    }


    /**
     * 注册套装条件和buff条件
     * @param event
     */
    @EventHandler
    public void onMythicConditionLoad(MythicConditionLoadEvent event)	{
        //注册套装条件
        if(event.getConditionName().equalsIgnoreCase("RoleSystemSuitsTag"))	{
            event.register(new SuitsTagCondition(event.getConfig()));
        }
        //注册buff条件
        if(event.getConditionName().equalsIgnoreCase("RoleSystemBuff"))	{
            event.register(new BuffCondition(event.getConfig()));
        }
        //注册技能等级条件
        if(event.getConditionName().equalsIgnoreCase("RoleSystemSkillLevel"))	{
            event.register(new SkillLevelCondition(event.getConfig()));
        }

    }


    /**
     * mm重载事件
     * @param event
     */
    @EventHandler
    public void onMythicReloadedEvent(MythicReloadedEvent event){
        SkillDataManager.register();
        PlaceholderManager.register();
    }


    /**
     * 实体死亡事件
     * @param event
     */
    @EventHandler
    public void onEntityDeathEvent(EntityDeathEvent event){
        Entity entity = event.getEntity();
        if(event instanceof Player) return;
        BuffManager.entityBuffList.remove(entity);
    }




}
