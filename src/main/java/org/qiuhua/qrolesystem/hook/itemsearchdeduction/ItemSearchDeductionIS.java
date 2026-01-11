package org.qiuhua.qrolesystem.hook.itemsearchdeduction;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.qiuhua.ItemSpace.api.ItemSpaceApi;
import org.qiuhua.qrolesystem.Main;
import org.qiuhua.qrolesystem.file.FileManager;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ItemSearchDeductionIS implements ItemSearchDeductionSystem {

    private final String spaceId = FileManager.config.getString("ItemSpace.ItemSpaceId");

    /**
     * 在玩家背包寻找物品 并返回数量
     * @param player 玩家对象
     * @param name 物品名称
     * @return 累计数量
     */
    @Override
    public ConcurrentHashMap<ItemStack, Integer> searchItem(Player player, String name) {
        ConcurrentHashMap<ItemStack, Integer> map = new ConcurrentHashMap<>();
        ItemStack itemStack = new ItemStack(Material.AIR);
        int value = 0;
        if(spaceId == null || spaceId.isEmpty()){
            value = ItemSpaceApi.findItem(player, name);
        }else {
            value = ItemSpaceApi.findItem(player, name, spaceId);
        }
        if(value != 0){
            map.put(itemStack, value);
        }
        return map;
    }
    /**
     * 获取玩家仓库的物品  这里无用 返回空对象即可
     * @param player 玩家对象
     * @return 返回结果
     */
    @Override
    public Map<String, Integer> getPutSuppliesAndQuantity(Player player) {
        return Map.of();
    }
    /**
     * 对比材料是否足够
     * @param map1 需要的材料
     * @param map2 这里没有用途
     * @return 返回结果
     */
    @Override
    public boolean checkMapContainsKeysAndValues(Map<String, Integer> map1, Map<String, Integer> map2, Player player) {
        boolean result = false;
        for(Map.Entry<String, Integer> entry : map1.entrySet()){
            String key = entry.getKey();
            Integer value = entry.getValue();
            //不检查扣钱项目
            if(key.equals("money")){
                continue;
            }
            Integer currentQuantity = 0;
            //获取他在仓库的数量
            if(spaceId == null || spaceId.isEmpty()){
                currentQuantity = ItemSpaceApi.findItem(player, key);
            }else {
                currentQuantity = ItemSpaceApi.findItem(player, key, spaceId);
            }
            Main.log("需要材料 => " + key + " X " + map1.get(key));
            //判断数量是不是足够
            if(currentQuantity != 0 && currentQuantity >= value){
                Main.log("是否足够 => true");
                result = true;
            }else {
                Main.log("是否足够 => false");
                Main.log("缺少材料 => " + key + " X " + (value - currentQuantity));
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
    public void delAdvanceSupplies(Player player, Map<String, Integer> map1) {
        for(String key : map1.keySet()){
            Integer value = map1.get(key);
            if(spaceId == null || spaceId.isEmpty()){
                ItemSpaceApi.takeItem(player, key, value);
            }else {
                ItemSpaceApi.takeItem(player, key, spaceId, value);
            }
        }
    }


    /**
     * 需要扣除的物品数量  这里无用
     * @param itemStack 物品对象
     * @param suppliesName 物品名称
     * @param map1 材料列表
     * @return 返回0完全扣除 返回-999不进行操作  返回其他则扣返回的数量
     */
    @Override
    public Integer reduceItemCount(ItemStack itemStack, String suppliesName, Map<String, Integer> map1) {
        return 0;
    }
}
