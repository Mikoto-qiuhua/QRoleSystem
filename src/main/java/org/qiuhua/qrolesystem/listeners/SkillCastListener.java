package org.qiuhua.qrolesystem.listeners;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.qiuhua.qrolesystem.Main;
import org.qiuhua.qrolesystem.api.event.BowForceEvent;
import org.qiuhua.qrolesystem.file.PluginConfig;
import org.qiuhua.qrolesystem.modules.role.RoleData;
import org.qiuhua.qrolesystem.modules.role.SlotData;
import org.qiuhua.qrolesystem.modules.triggers.ButtonTriggers;
import org.qiuhua.qrolesystem.playerdata.PlayerData;
import org.qiuhua.qrolesystem.playerdata.PlayerDataManager;
import priv.seventeen.artist.arcartx.event.client.ClientKeyPressEvent;

public class SkillCastListener implements Listener {


    public static void register() {
        if (PluginConfig.skillRelease.isEnable()) {
            Bukkit.getPluginManager().registerEvents(new SkillCastListener(), Main.plugin);
            Main.plugin.getLogger().info("已启用按键释放技能");
        }
    }


    /**
     * 普通按键 用来处理AX按键技能施法
     * @param event
     */
    @EventHandler
    public void onClientKeyPressEvent(ClientKeyPressEvent event){
        Player player = event.getPlayer();
        String keyId = event.getKeyName();
        PlayerData playerData = PlayerDataManager.getPlayerData(player);
        RoleData roleData = playerData.getUseRoleData();
        if(roleData == null) return;
        //如果启用了拿武器才能放技能
        if(PluginConfig.skillRelease.isUseArms()){
            //当前手持槽位不对
            if(PluginConfig.equipSlotMapping.getMap().get("QRoleSystemMainHand") != player.getInventory().getHeldItemSlot()){
                return;
            }
            //或者当前主手物品是null
            if(roleData.getEquipMap().get("QRoleSystemMainHand").getItemStack() == null){
                return;
            }
        }
        roleData.getButtonTriggersList().forEach(buttonTrigger -> {
            if(buttonTrigger.getStringValue().equalsIgnoreCase(keyId)){
                buttonTrigger.castSkill(player, roleData);
                Main.log("触发角色 " + roleData.getRoleId() + " 自定义按键技能 " + buttonTrigger.getSkill() + " | 按键 " + keyId);
            }
        });

    }

    /**
     * 玩家左右键交互触发技能
     * @param event
     */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerInteractEvent(PlayerInteractEvent event){
        Player player = event.getPlayer();
        Action action = event.getAction();
        if(action == Action.PHYSICAL) return;
        //获取玩家数据
        PlayerData playerData = PlayerDataManager.getPlayerData(player);
        //获取角色数据
        RoleData roleData = playerData.getUseRoleData();
        if(roleData == null) return;
        //如果启用了拿武器才能放技能
        if(PluginConfig.skillRelease.isUseArms()){
            //当前手持槽位不对
            if(PluginConfig.equipSlotMapping.getMap().get("QRoleSystemMainHand") != player.getInventory().getHeldItemSlot()){
                return;
            }
            //或者当前主手物品是null
            if(roleData.getEquipMap().get("QRoleSystemMainHand").getItemStack() == null){
                return;
            }
        }


        String keyId;
        //这里检查左右键直接释放的技能
        if(action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK){
            keyId = "Right";
        } else if (action == Action.LEFT_CLICK_AIR || action == Action.LEFT_CLICK_BLOCK) {
            keyId = "Left";
        } else {
            keyId = null;
        }
        if(keyId != null){
            roleData.getButtonTriggersList().forEach(buttonTrigger -> {
                if(buttonTrigger.getStringValue().equalsIgnoreCase(keyId)){
                    buttonTrigger.castSkill(player, roleData);
                    Main.log("触发角色 " + roleData.getRoleId() + " 左右键交互技能 " + buttonTrigger.getSkill() + " | 按键 " + keyId);
                }
            });
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onBowForceEvent(BowForceEvent event){
        if(event.isCancelled()) return;

        Player player = event.getPlayer();
        double force = event.getForce();
        //获取玩家数据
        PlayerData playerData = PlayerDataManager.getPlayerData(player);
        //获取角色数据
        RoleData roleData = playerData.getUseRoleData();
        if(roleData == null) return;
        //如果启用了拿武器才能放技能
        if(PluginConfig.skillRelease.isUseArms()){
            //当前手持槽位不对
            if(PluginConfig.equipSlotMapping.getMap().get("QRoleSystemMainHand") != player.getInventory().getHeldItemSlot()){
                return;
            }
            //或者当前主手物品是null
            if(roleData.getEquipMap().get("QRoleSystemMainHand").getItemStack() == null){
                return;
            }
        }
        roleData.getDrawBowTriggersList().forEach(drawBowTrigger -> {
            if(drawBowTrigger.getDoubleValue() == -1 || force >= drawBowTrigger.getDoubleValue()){
                drawBowTrigger.castSkill(player, roleData);
                Main.log("触发角色 " + roleData.getRoleId() + " 自定义蓄力射箭技能 " + drawBowTrigger.getSkill() + " | 蓄力进度 " + force);
            }
        });
    }




}
