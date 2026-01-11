package org.qiuhua.qrolesystem.modules.hud;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.qiuhua.qrolesystem.Main;
import org.qiuhua.qrolesystem.file.FileManager;
import org.qiuhua.qrolesystem.modules.role.RoleData;
import org.qiuhua.qrolesystem.modules.state.UnlockedState;
import org.qiuhua.qrolesystem.playerdata.PlayerData;
import org.qiuhua.qrolesystem.playerdata.PlayerDataManager;
import priv.seventeen.artist.arcartx.api.ArcartXAPI;
import priv.seventeen.artist.arcartx.core.ui.adapter.ArcartXUI;
import priv.seventeen.artist.arcartx.core.ui.adapter.CallBackType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class RoleSystemHUDHandler {


    //界面配置对象
    public static ArcartXUI arcartXUI;


    /**
     * 在ax内注册ui以及回调函数
     */
    public static void registerUi(){
        arcartXUI = ArcartXAPI.getUIRegistry().register("RoleSystem:HUD", FileManager.hud);
        //回调函数 包处理
        arcartXUI.registerCallBack(CallBackType.PACKET, callData -> {
            //包头
            String identifier = callData.identifier().toLowerCase();
            //数据合集
            List<String> data = callData.data();
            Player player = callData.player();
            //获取当前玩家查看的玩家数据 通常来说查看的数据也是玩家自己  但如果玩家查看的是他人数据 那playerdata则是他人的
            PlayerData playerData = PlayerDataManager.getPlayerData(player);
            if(data.isEmpty() || playerData == null) return;
            if(identifier.equalsIgnoreCase("rolesystem")){
                Main.log("[UI系统] " + "收到包 " + identifier + " | " + data);
            }
        });
        Main.plugin.getLogger().info("已注册角色HUD | ID: RoleSystem:HUD");

    }


    /**
     * 给当前hud发送指定的角色信息
     * level 角色当前等级
     * levelMax 角色最大等级
     * levelExp 当前升级需要的经验
     * levelExpMax 当前升级需要的最大经验
     * roleId 角色名称
     * customBarData 机制条是map key是机制条名称 value是机制条数据
     *      value 当前的值
     *      valueMax 最大值
     *
     *
     * @param player
     * @param roleData
     */
    public static void sendRoleInfo(Player player, RoleData roleData){
        Bukkit.getScheduler().runTaskAsynchronously(Main.plugin, ()-> {
            if(roleData == null) return;
            Map<String, Object> packet = new HashMap<>();
            packet.put("level", roleData.getLevel());
            packet.put("levelMax", roleData.getLevelExpDataMap().lastKey());
            packet.put("exp", roleData.getExp());
            packet.put("expMax", roleData.getExpMax());
            packet.put("roleId", roleData.getRoleId());
            Map<String, Object> customBarDataMap = new HashMap<>();
            roleData.getCustomBarDataMap().forEach((id, customBarData) -> {
                Map<String, Object> map = new HashMap<>();
                map.put("value", customBarData.getValue());
                map.put("valueMax", customBarData.getValueMax(player));
                customBarDataMap.put(id, map);
            });
            packet.put("customBarData", customBarDataMap);
            arcartXUI.sendPacket(player, "RoleSystemHUDRoleInfo", packet);
        });

    }

    /**
     * 给当前hud发送指定的角色customBarData信息
     * roleId 角色名称
     * customBarData 机制条是map key是机制条名称 value是机制条数据
     *      value 当前的值
     *      valueMax 最大值
     * @param player
     * @param roleData
     */
    public static void sendRoleCustomBarDataInfo(Player player, RoleData roleData){
        Bukkit.getScheduler().runTaskAsynchronously(Main.plugin, ()-> {
            if(roleData == null) return;
            Map<String, Object> packet = new HashMap<>();
            packet.put("roleId", roleData.getRoleId());
            Map<String, Object> customBarDataMap = new HashMap<>();
            roleData.getCustomBarDataMap().forEach((id, customBarData) -> {
                Map<String, Object> map = new HashMap<>();
                map.put("value", customBarData.getValue());
                map.put("valueMax", customBarData.getValueMax(player));
                customBarDataMap.put(id, map);
            });
            packet.put("customBarData", customBarDataMap);
            arcartXUI.sendPacket(player, "RoleSystemHUDRoleCustomBarDataInfo", packet);
        });

    }



    /**
     * 给当前hud发送指定的角色的等级信息
     * level 角色当前等级
     * levelMax 角色最大等级
     * exp 当前升级需要的经验
     * expMax 当前升级需要的最大经验
     * @param player
     * @param roleData
     */
    public static void sendRoleLevelInfo(Player player, RoleData roleData){
        Bukkit.getScheduler().runTaskAsynchronously(Main.plugin, ()-> {
            if(roleData == null) return;
            Map<String, Object> packet = new HashMap<>();
            packet.put("level", roleData.getLevel());
            packet.put("levelMax", roleData.getLevelExpDataMap().lastKey());
            packet.put("exp", roleData.getExp());
            packet.put("expMax", roleData.getExpMax());
            packet.put("roleId", roleData.getRoleId());
            arcartXUI.sendPacket(player, "RoleSystemHUDRoleLevelInfo", packet);
        });
    }







    public static void open(Player player){
        PlayerData playerData = PlayerDataManager.getPlayerData(player);
        if(!playerData.getIsUnlocked()){
            Main.log("数据未加载完成");
            return;
        }
        RoleData roleData = playerData.getUseRoleData();
        if(roleData == null) return;
        Bukkit.getScheduler().runTaskAsynchronously(Main.plugin, ()->{
            arcartXUI.open(player, ()->{
                sendRoleInfo(player, roleData);
            });
        });
    }




    /**
     * 重新加载ui
     */
    public static void reload(){
        ArcartXAPI.getUIRegistry().reload("RoleSystem:HUD", FileManager.hud);
        Main.plugin.getLogger().info("重新加载角色HUD | ID: RoleSystem:HUD");
    }

}
