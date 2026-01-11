package org.qiuhua.qrolesystem.hook.attributesystem;

import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Map;

public interface IAttributeSystem {
    void removeAttribute(LivingEntity entity, String attributesKey);
    void addItemAttribute(LivingEntity entity, List<ItemStack> itemList, String attributesKey);
    void addLoreAttribute(LivingEntity entity, List<String> loreList, String attributesKey);
    Double getAttribute(LivingEntity entity, String attributesKey);
    void update(LivingEntity entity);
}
