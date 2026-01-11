package org.qiuhua.qrolesystem.hook.itemsearchdeduction;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public interface ItemSearchDeductionSystem {

    ConcurrentHashMap<ItemStack, Integer> searchItem(Player player, String name);

    Map<String, Integer> getPutSuppliesAndQuantity(Player player);

    boolean checkMapContainsKeysAndValues(Map<String, Integer> map1, Map<String, Integer> map2, Player player);


    void delAdvanceSupplies(Player player, Map<String, Integer> map1);

    Integer reduceItemCount(ItemStack itemStack, String suppliesName, Map<String, Integer> map1);
}
