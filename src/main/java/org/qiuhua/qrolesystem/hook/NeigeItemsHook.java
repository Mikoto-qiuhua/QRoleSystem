package org.qiuhua.qrolesystem.hook;

import org.bukkit.Bukkit;
import org.bukkit.inventory.ItemStack;
import org.qiuhua.qrolesystem.Main;
import pers.neige.neigeitems.manager.ItemManager;

public class NeigeItemsHook {



    public static ItemManager itemManager;

    public static boolean register() {
        if (Bukkit.getServer().getPluginManager().getPlugin("NeigeItems") == null) {
            Main.plugin.getLogger().info("未找到NeigeItem");
            return false;
        }
        itemManager = ItemManager.INSTANCE;
        return true;
    }

    public static ItemStack getItem(String itemId){
        Main.plugin.getLogger().info("已启用NeigeItem物品获取兼容");
        if (itemManager == null) return null;
        return itemManager.getItemStack(itemId);

    }

}
