package org.qiuhua.qrolesystem.hook;

import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.qiuhua.qrolesystem.Main;

public class EconomyHook {


    public static Economy econ = null;

    public static boolean register() {
        if (Bukkit.getServer().getPluginManager().getPlugin("Vault") == null) {
            return false;
        }
        RegisteredServiceProvider<Economy> rsp = Bukkit.getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            return false;
        }

        econ = rsp.getProvider();
        return true;
    }


    //扣除指定经济 会返回是否扣除成功
    public static Boolean deductMoney(Player player, Double money){
        if (econ == null){
            return true;
        }
        //获取玩家余额
        double balance = econ.getBalance(player);
        double m = Math.round(money * 100.0) / 100.0;
        //判断余额是否足够
        if(balance >= money){
            EconomyResponse response = econ.withdrawPlayer(player, m); // 扣除玩家的经济
            // 检查是否成功扣除
            if (response.transactionSuccess()) {
                return true;
            } else {
                // 打印错误信息
                Main.logError(response.errorMessage);
                return false;
            }
        }
        return false;
    }

    public static Boolean giveMoney(Player player, double amount) {
        if (econ == null){
            return true;
        }
        double m = Math.round(amount * 100.0) / 100.0;
        EconomyResponse response = econ.depositPlayer(player, m);
        // 检查是否给予成功
        if (response.transactionSuccess()) {
            return true;
        } else {
            // 打印错误信息
            Main.logError(response.errorMessage);
            return false;
        }
    }





    public static Economy getEconomy() {
        return econ;
    }

}
