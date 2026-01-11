package org.qiuhua.qrolesystem.hook.attributesystem;

import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;
import org.serverct.ersha.AttributePlus;
import org.serverct.ersha.api.AttributeAPI;
import org.serverct.ersha.attribute.data.AttributeData;

import java.util.ArrayList;
import java.util.List;

public class AttributeAP implements IAttributeSystem {
    @Override
    public void removeAttribute(LivingEntity entity, String attributesKey) {
        AttributeData attributeData = AttributePlus.attributeManager.getAttributeData(entity);
        AttributeAPI.takeSourceAttribute(attributeData, attributesKey);
    }

    @Override
    public void addItemAttribute(LivingEntity entity, List<ItemStack> itemList, String attributesKey) {
        AttributeData attributeData = AttributePlus.attributeManager.getAttributeData(entity);
        List<String> loreList = new ArrayList<>();
        itemList.forEach(itemStack -> {
            loreList.addAll(itemStack.getItemMeta().getLore());
        });
        AttributeAPI.addSourceAttribute(attributeData, attributesKey, loreList);
    }

    @Override
    public void addLoreAttribute(LivingEntity entity, List<String> loreList, String attributesKey) {
        AttributeData attributeData = AttributePlus.attributeManager.getAttributeData(entity);
        AttributeAPI.addSourceAttribute(attributeData, attributesKey, loreList);
    }

    @Override
    public Double getAttribute(LivingEntity entity, String attributesKey) {
        return 0.0;
    }

    @Override
    public void update(LivingEntity entity) {
        AttributeAPI.updateAttribute(entity);
    }



}
