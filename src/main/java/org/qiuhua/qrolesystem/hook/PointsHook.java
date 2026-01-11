package org.qiuhua.qrolesystem.hook;

import org.black_ixx.playerpoints.PlayerPoints;
import org.black_ixx.playerpoints.PlayerPointsAPI;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class PointsHook {


    public static PlayerPointsAPI playerPointsAPI = null;

    public static void register() {
        if (Bukkit.getServer().getPluginManager().getPlugin("PlayerPoints") == null) {
            return;
        }
        playerPointsAPI = PlayerPoints.getInstance().getAPI();
    }

    public static Boolean deductMoney(Player player, Double money){
        if(playerPointsAPI == null) return true;
        return playerPointsAPI.take(player.getUniqueId(), money.intValue());

    }
}
