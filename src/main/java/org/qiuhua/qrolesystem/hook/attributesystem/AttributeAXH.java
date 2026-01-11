package org.qiuhua.qrolesystem.hook.attributesystem;

import cn.bukkitmc.hero.AttributeAPI;
import cn.bukkitmc.hero.api.AttributeData;
import com.skillw.attsystem.api.AttrAPI;
import com.skillw.attsystem.api.attribute.compound.AttributeDataCompound;
import com.skillw.attsystem.api.compiled.CompiledData;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class AttributeAXH implements IAttributeSystem {
    @Override
    public void removeAttribute(LivingEntity entity, String attributesKey) {
        AttributeAPI.takeSourAttr(entity, attributesKey);
    }

    @Override
    public void addItemAttribute(LivingEntity entity, List<ItemStack> itemList, String attributesKey) {
        List<String> loreList = new ArrayList<>();
        itemList.forEach(itemStack -> {
            loreList.addAll(itemStack.getItemMeta().getLore());
        });
        AttributeData attributeData = AttributeAPI.readAttributes(loreList);
        AttributeAPI.addSourAttr(entity, attributesKey, attributeData);
    }

    @Override
    public void addLoreAttribute(LivingEntity entity, List<String> loreList, String attributesKey) {
        AttributeData attributeData = AttributeAPI.readAttributes(loreList);
        AttributeAPI.addSourAttr(entity, attributesKey, attributeData);
    }

    @Override
    public Double getAttribute(LivingEntity entity, String attributesKey) {
        return AttributeAPI.getAttrData(entity).getRandomValue(attributesKey);
    }

    @Override
    public void update(LivingEntity entity) {
        AttributeAPI.update(entity);
    }



}
