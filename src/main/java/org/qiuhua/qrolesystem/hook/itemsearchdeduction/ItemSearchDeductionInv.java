package org.qiuhua.qrolesystem.hook.itemsearchdeduction;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.qiuhua.qrolesystem.Main;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ItemSearchDeductionInv implements ItemSearchDeductionSystem {

    /**
     * 在玩家背包寻找物品 并返回数量
     * @param player 玩家对象
     * @param name 物品名称
     * @return 累计数量
     */
    @Override
    public ConcurrentHashMap<ItemStack, Integer> searchItem(Player player, String name){
        ConcurrentHashMap<ItemStack, Integer> map = new ConcurrentHashMap<>();
        for(ItemStack item : player.getInventory().getContents()){
            if(item == null || item.getType() == Material.AIR){
                continue;
            }
            ItemMeta itemMeta = item.getItemMeta();
            //如果有物品数据 并且物品设置了名称
            if(itemMeta != null && itemMeta.hasDisplayName()){
                if(name.equals(itemMeta.getDisplayName())){
                    map.put(item, item.getAmount());
                }
                continue;
            }
            Material type = Material.getMaterial(name);
            if(type != null && item.getType() == type){
                map.put(item, item.getAmount());
            }
        }
        return map;
    }

    /**
     * 获取玩家背包的物品
     * @param player 玩家对象
     * @return 返回结果
     */
    @Override
    public Map<String, Integer> getPutSuppliesAndQuantity(Player player){
        Map<String, Integer> putSuppliesAndQuantityMap = new HashMap<>();
        for(ItemStack item : player.getInventory().getContents()){
            //如果是空气或者是null就跳过这次获取
            if(item == null || item.getType() == Material.AIR){
                continue;
            }

            ItemMeta itemMeta = item.getItemMeta();
            //获取这个物品的id
            String itemName;
            //如果有物品数据 并且物品设置了名称
            if(itemMeta != null && itemMeta.hasDisplayName()){
                itemName = itemMeta.getDisplayName();
            }else {
                itemName = String.valueOf(item.getType());
            }
            //获取这个物品的数量
            Integer quantity = item.getAmount();
            //相同的物品就叠加在一起
            if (putSuppliesAndQuantityMap.containsKey(itemName)) {
                putSuppliesAndQuantityMap.put(itemName, putSuppliesAndQuantityMap.get(itemName) + quantity);
            } else {
                putSuppliesAndQuantityMap.put(itemName, quantity);
            }



        }
        return putSuppliesAndQuantityMap;
    }
    /**
     * 对比材料是否足够
     * @param map1 需要的材料
     * @param map2 界面上提供的材料
     * @return 返回结果
     */
    @Override
    public boolean checkMapContainsKeysAndValues(Map<String, Integer> map1, Map<String, Integer> map2, Player player){
        boolean result = false;
        for(Map.Entry<String, Integer> entry : map1.entrySet()){
            String key = entry.getKey();
            Integer value = entry.getValue();
            //不检查扣钱项目
            if(key.equals("money")){
                continue;
            }
            //如果 map2 包含 key  如果需要的材料在map2里面
            if(map2.containsKey(key)){
                //判断数量是不是足够
                Main.log("需要材料 => " + key + " X " + map1.get(key));
                Main.log("是否足够 => " + (value <= map2.get(key)));
                if(map2.get(key) >= value){
                    //如果够 就改成true
                    result = true;
                }else{
                    //如果有一个不够 改成false 结束循环
                    Main.log("缺少材料 => " + key + " X " + (value - map2.get(key)));
                    result = false;
                    break;
                }
            }else{
                Main.log("缺少材料 => " + key + " X " + value);
                result = false;
                break;
            }
        }
        return result;
    }

    /**
     * 扣除需要的材料
     * @param player 玩家对象
     * @param map1 需要的材料列表
     */
    @Override
    public void delAdvanceSupplies(Player player, Map<String, Integer> map1){
        //遍历物品
        for(ItemStack item : player.getInventory().getContents()){
            //如果是空气或者是null就跳过这次获取
            if(item == null || item.getType() == Material.AIR){
                continue;
            }
            ItemMeta itemMeta = item.getItemMeta();
            String itemName;
            //如果有物品数据 并且物品设置了名称
            if(itemMeta != null && itemMeta.hasDisplayName()){
                itemName = itemMeta.getDisplayName();
            }else {
                itemName = String.valueOf(item.getType());
            }

            //需要扣除的数量
            int delAmount = reduceItemCount(item, itemName, map1);
            if(delAmount == -999){
                continue;
            }
            if(delAmount == 0){
                //移除物品
                player.getInventory().remove(item);
            }else{
                item.setAmount(delAmount);
            }
        }
    }


    /**
     * 需要扣除的物品数量
     * @param itemStack 物品对象
     * @param suppliesName 物品名称
     * @param map1 材料列表
     * @return 返回0完全扣除 返回-999不进行操作  返回其他则扣返回的数量
     */
    @Override
    public Integer reduceItemCount(ItemStack itemStack, String suppliesName, Map<String, Integer> map1){
        if(!map1.containsKey(suppliesName)){
            return -999;
        }


        //获取需要扣除的数量
        Integer delAmount = map1.get(suppliesName);
        //获取物品数量
        Integer amount = itemStack.getAmount();
        //获取剩余数量
        int v = amount - delAmount;
        //如果物品不够扣
        if(v < 0){
            map1.put(suppliesName, Math.abs(v));
            return 0;
        }
        //如果够扣
        map1.remove(suppliesName);
        return amount - delAmount;
    }
}
