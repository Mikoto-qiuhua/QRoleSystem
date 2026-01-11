package org.qiuhua.qrolesystem.hook;

import me.mkbaka.ketherfactory.KetherFactory;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.qiuhua.qrolesystem.Main;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

public class KetherFactoryHook {

    public static KetherFactory ketherFactory = null;


    public static boolean register() {
        if (Bukkit.getServer().getPluginManager().getPlugin("KetherFactory") == null) {
            Main.plugin.getLogger().info("未找到KetherFactory");
            return false;
        }
        ketherFactory = KetherFactory.INSTANCE;
        Main.plugin.getLogger().info("已启用KetherFactory的keher功能");
        return true;
    }



    public static CompletableFuture<?> parseKether(String script, Player player, Map<String , Objects> map){
        if(ketherFactory != null){
            return KetherFactory.eval(script, player, map);
        }else {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), script);
        }
        return null;
    }

    public static void parseKether(List<String> script, List<Player> players, Map<String , Objects> map){
        players.forEach(player -> {
            for (String s : script){
                if(ketherFactory != null){
                    KetherFactory.eval(s, player, map);
                }else {
                    Bukkit.dispatchCommand(Bukkit.getConsoleSender(), s);
                }
            }
        });
    }

    public static void parseKether(List<String> script, Player player, Map<String , Objects> map){
        for (String s : script){
            if(ketherFactory != null){
                KetherFactory.eval(s, player, map);
            }else {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), s);
            }
        }


    }







}
