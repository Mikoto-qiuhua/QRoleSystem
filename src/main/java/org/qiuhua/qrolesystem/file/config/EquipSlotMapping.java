package org.qiuhua.qrolesystem.file.config;

import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.qiuhua.qrolesystem.Main;
import org.qiuhua.qrolesystem.utils.StringTool;
import priv.seventeen.artist.arcartx.api.ArcartXAPI;
import priv.seventeen.artist.arcartx.util.ItemStackUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EquipSlotMapping {
    @Getter
    private final Boolean enable;
    @Getter
    private ItemStack fillItem = null;
    @Getter
    private final Map<String, Integer> map = new HashMap<>();
    @Getter
    private final Boolean removeLore;
    
    public EquipSlotMapping(ConfigurationSection section){
        map.clear();
        this.removeLore = section.getBoolean("removeLore", true);
        this.enable = section.getBoolean("enable", true);
        //构建占位物品
        ConfigurationSection itemSection = section.getConfigurationSection("fillItem");
        if(itemSection != null){
            String name = StringTool.colorCodeConversion(itemSection.getString("name", "null"));
            String material = itemSection.getString("material", "BARRIER");
            Material type = Material.getMaterial(material);
            List<String> lore = StringTool.colorCodeConversion(section.getStringList("lore"));
            if (type == null){
                Main.logError("错误->构建fillItem物品时材质不正确");
                return;
            }
            ItemStack stack = new ItemStack(type);
            ItemMeta meta = stack.getItemMeta();
            if (meta == null){
                Main.logError("错误->构建fillItem物品时meta为null");
                return;
            }
            meta.setDisplayName(name);
            meta.setLore(lore);
            stack.setItemMeta(meta);
            String model = itemSection.getString("model", null);
            if(model != null){
                ItemStackUtils.setModel(stack, model);
            }
            fillItem = stack;
        }
        ConfigurationSection slotSection = section.getConfigurationSection("slot");
        if(slotSection != null){
            for(String axSlotId : slotSection.getKeys(false)){
                Integer slotId = slotSection.getInt(axSlotId);
                map.put(axSlotId, slotId);
            }
        }
    }
}
