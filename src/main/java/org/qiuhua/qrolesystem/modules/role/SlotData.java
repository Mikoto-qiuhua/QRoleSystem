package org.qiuhua.qrolesystem.modules.role;

import lombok.Getter;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.qiuhua.qrolesystem.hook.KetherFactoryHook;
import org.qiuhua.qrolesystem.hook.NeigeItemsHook;
import org.qiuhua.qrolesystem.modules.condition.ConditionManager;
import org.qiuhua.qrolesystem.utils.StringTool;
import priv.seventeen.artist.arcartx.util.ItemStackUtils;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.List;

public class SlotData {
    @Getter
    private final List<String> itemCondition;
    @Getter
    private final String conditionType;
    @Getter
    private final String defaultItem;
    @Getter
    private final String slotId;
    @Getter
    @Nullable
    private ItemStack itemStack;
    @Nullable
    private final String condition;
    @Nullable
    @Getter
    private String skill = null;

    public SlotData(ConfigurationSection config, String slotId){
        this.slotId = slotId;
        this.condition = config.getString("condition", null);
        this.itemCondition = StringTool.colorCodeConversion(config.getStringList("itemCondition"));
        this.conditionType = config.getString("conditionType", "lore");
        this.defaultItem = config.getString("defaultItem", "");
        //如果设置了默认物品那就在ni那边获取一个
        if(!defaultItem.isEmpty()){
            ItemStack itemStack = NeigeItemsHook.getItem(defaultItem);
            if(itemStack != null) {
                this.itemStack = itemStack;
                this.skill = ItemStackUtils.getTag(itemStack, "RoleSystemSkill");
            }
        }
    }

    /**
     * 检查这个物品符不符合放入条件
     * @param itemStack
     * @return
     */
    public Boolean checkItem(ItemStack itemStack){
        return ConditionManager.checkItem(conditionType, itemCondition, itemStack);
    }


    /**
     * 检查条件
     * @param player
     * @return
     */
    public Boolean checkCondition(Player player){
        if(condition == null) return true;
        return (Boolean) KetherFactoryHook.parseKether(condition, player, new HashMap<>()).getNow(null);
    }



    /**
     * 将物品从槽位内取出 会清理回来的物品
     * @return
     */
    public ItemStack takeItemStack(){
        ItemStack itemStack = this.itemStack.clone();
        this.itemStack = null;
        this.skill = null;
        return itemStack;
    }


    /**
     * 将物品放置到槽位内
     * @param itemStack
     * @return
     */
    public void putItemStack(ItemStack itemStack){
        this.itemStack = itemStack.clone();
        this.skill = ItemStackUtils.getTag(this.itemStack, "RoleSystemSkill");
    }




}
