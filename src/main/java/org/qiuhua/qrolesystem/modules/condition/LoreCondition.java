package org.qiuhua.qrolesystem.modules.condition;

import org.bukkit.inventory.ItemStack;

import org.qiuhua.qrolesystem.api.condition.ICondition;

import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LoreCondition implements ICondition {


    @Override
    public boolean result(ItemStack itemStack, String condition) {
        if(condition.isEmpty()) return true;
        //获取物品lore 没有则为null
        List<String> loreList = Objects.requireNonNull(itemStack.getItemMeta()).getLore();
        if(loreList != null && !loreList.isEmpty()) {
            Pattern pattern = Pattern.compile(condition);
            for(String lore : loreList) {
                Matcher matcher = pattern.matcher(lore);
                if(matcher.find()) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public boolean result(ItemStack itemStack, List<String> conditionList) {
        if(conditionList.isEmpty()) return true;
        //获取物品lore 没有则为null
        List<String> loreList = Objects.requireNonNull(itemStack.getItemMeta()).getLore();
        if(loreList == null || loreList.isEmpty()) return false;
        for(String condition : conditionList) {
            Pattern pattern = Pattern.compile(condition);
            for (String lore : loreList) {
                Matcher matcher = pattern.matcher(lore);
                if (matcher.find()) {
                    return true;
                }
            }
        }
        return false;

    }



    @Override
    public String toString() {
        return "Item Lore condition";
    }

}
