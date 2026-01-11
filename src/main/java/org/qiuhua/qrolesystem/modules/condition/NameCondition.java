package org.qiuhua.qrolesystem.modules.condition;

import org.bukkit.inventory.ItemStack;
import org.qiuhua.qrolesystem.api.condition.ICondition;


import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NameCondition implements ICondition {


    @Override
    public boolean result(ItemStack itemStack, String condition) {
        String name = itemStack.getItemMeta().getDisplayName().isEmpty() ? itemStack.getType().name() : itemStack.getItemMeta().getDisplayName();
        Pattern pattern = Pattern.compile(condition);
        Matcher matcher = pattern.matcher(name);
        if(matcher.find()) {
            return true;
        }
        return false;
    }



    @Override
    public boolean result(ItemStack itemStack, List<String> conditionList) {
        String name = itemStack.getItemMeta().getDisplayName().isEmpty() ? itemStack.getType().name() : itemStack.getItemMeta().getDisplayName();
        for(String condition : conditionList) {
            Pattern pattern = Pattern.compile(condition);
            Matcher matcher = pattern.matcher(name);
            if(matcher.find()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String toString() {
        return "Item Name condition";
    }
}
