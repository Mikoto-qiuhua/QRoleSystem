package org.qiuhua.qrolesystem.listeners;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.qiuhua.qrolesystem.Main;
import org.qiuhua.qrolesystem.file.PluginConfig;
import org.qiuhua.qrolesystem.modules.role.RoleData;
import org.qiuhua.qrolesystem.modules.triggers.ButtonTriggers;
import org.qiuhua.qrolesystem.playerdata.PlayerData;
import org.qiuhua.qrolesystem.playerdata.PlayerDataManager;
import priv.seventeen.artist.arcartx.event.client.ClientKeyGroupPressEvent;
import priv.seventeen.artist.arcartx.event.client.ClientKeyPressEvent;

public class ButtonSwitchListener implements Listener {


    public static void register() {
        if(PluginConfig.roleSystem.getButtonSwitch()) {
            Bukkit.getPluginManager().registerEvents(new ButtonSwitchListener(), Main.plugin);
            Main.plugin.getLogger().info("已启用按键切换角色");
        }
    }


    /**
     * 客户端按键组触发 用来处理切换角色的
     * @param event
     */
    @EventHandler
    public void onClientKeyGroupPressEvent(ClientKeyGroupPressEvent event){
        Player player = event.getPlayer();
        String keyId = event.getGroupID();
        //Main.log(keyId);
        if(keyId.startsWith("切换角色")){
            String[] parts = keyId.split("(?<=\\D)(?=\\d)");
            int roleNumber = Integer.parseInt(parts[1]);
            PlayerData playerData = PlayerDataManager.getPlayerData(player);
            playerData.switchRole(roleNumber);
        }
    }
}
