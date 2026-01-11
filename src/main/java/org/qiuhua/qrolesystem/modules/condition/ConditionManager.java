package org.qiuhua.qrolesystem.modules.condition;

import org.bukkit.inventory.ItemStack;
import org.qiuhua.qrolesystem.Main;
import org.qiuhua.qrolesystem.api.condition.ICondition;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.List;

public class ConditionManager {


    public static final HashMap<String, ICondition> conditionManager = new HashMap<>();


    /**
     * 注册一个条件类型
     * @param id
     * @param condition
     */
    public static void register(String id, ICondition condition){
        conditionManager.put(id, condition);
        Main.plugin.getLogger().info("物品条件类型加载 " + id);
    }


    /**
     * 获取一个条件类型
     * @param id
     * @return 可能为null
     */
    @Nullable
    public static ICondition get(String id){
        return conditionManager.get(id);
    }


    /**
     * 使用特定条件检查这个物品符不符合 如果没有这个条件类型 那就返回true
     * @param id
     * @param condition
     * @param itemStack
     * @return
     */
    public static Boolean checkItem(String id, String condition, ItemStack itemStack){
        ICondition iCondition = conditionManager.get(id);
        if(iCondition == null) return true;
        return iCondition.result(itemStack, condition);
    }



    public static Boolean checkItem(String id, List<String> conditionList, ItemStack itemStack){
        ICondition iCondition = conditionManager.get(id);
        if(iCondition == null) return true;
        return iCondition.result(itemStack, conditionList);
    }









}
