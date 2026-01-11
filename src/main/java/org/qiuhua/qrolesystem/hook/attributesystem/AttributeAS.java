package org.qiuhua.qrolesystem.hook.attributesystem;

import com.skillw.attsystem.api.AttrAPI;
import com.skillw.attsystem.api.attribute.compound.AttributeDataCompound;
import com.skillw.attsystem.api.compiled.CompiledData;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Map;

public class AttributeAS implements IAttributeSystem {
    @Override
    public void removeAttribute(LivingEntity entity, String attributesKey) {
        AttrAPI.removeCompiledData(entity, attributesKey);
    }

    @Override
    public void addItemAttribute(LivingEntity entity, List<ItemStack> itemList, String attributesKey) {
        CompiledData attribute = AttrAPI.readItems(itemList, entity, null);
        AttrAPI.addCompiledData(entity, attributesKey, attribute);
    }

    @Override
    public void addLoreAttribute(LivingEntity entity, List<String> loreList, String attributesKey) {
        CompiledData attribute = AttrAPI.read(loreList, entity, null);
        if(attribute != null){
            AttrAPI.addCompiledData(entity, attributesKey, attribute);
        }
    }

    @Override
    public Double getAttribute(LivingEntity entity, String attributesKey) {
        AttributeDataCompound attrData = AttrAPI.getAttrData(entity.getUniqueId());
        if(attrData == null){
            return null;
        }

        return attrData.getAttrValue(attributesKey, "total");
    }

    @Override
    public void update(LivingEntity entity) {
        AttrAPI.updateSync(entity);
    }



}
