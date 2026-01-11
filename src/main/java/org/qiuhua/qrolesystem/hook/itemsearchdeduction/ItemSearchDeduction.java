package org.qiuhua.qrolesystem.hook.itemsearchdeduction;

import org.bukkit.entity.Player;
import org.qiuhua.qrolesystem.Main;
import org.qiuhua.qrolesystem.file.FileManager;
import org.qiuhua.qrolesystem.file.PluginConfig;


public class ItemSearchDeduction {

    private static ItemSearchDeductionSystem itemSearchDeductionSystem;

    private static ItemSearchDeductionSystem itemSearchDeductionSystemInv;

    public static void register(){
        itemSearchDeductionSystemInv = new ItemSearchDeductionInv();
        //如果开启了ax版的
        if(PluginConfig.itemSpace.isEnable()){
            itemSearchDeductionSystem = new ItemSearchDeductionIS();
            Main.plugin.getLogger().info("已启用ItemSpace物品获取兼容");
        }
    }


    /**
     * 如果玩家有权限 或者没有设置权限 那就允许在仓库扣
     * @param player
     * @return
     */
    public static ItemSearchDeductionSystem getItemSearchDeductionSystem(Player player){
        if(itemSearchDeductionSystem == null) return itemSearchDeductionSystemInv;
        if(PluginConfig.itemSpace.getPermissions().isEmpty() || player.hasPermission(PluginConfig.itemSpace.getPermissions())){
            return itemSearchDeductionSystem;
        }
        return itemSearchDeductionSystemInv;
    }

}
