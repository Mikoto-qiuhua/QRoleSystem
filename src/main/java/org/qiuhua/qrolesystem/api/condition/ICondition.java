package org.qiuhua.qrolesystem.api.condition;

import org.bukkit.inventory.ItemStack;

import java.util.List;

public interface ICondition{
    boolean result(ItemStack itemStack, String condition);

    boolean result(ItemStack itemStack, List<String> conditionList);

}
