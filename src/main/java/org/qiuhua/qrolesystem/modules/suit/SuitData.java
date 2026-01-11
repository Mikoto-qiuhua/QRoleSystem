package org.qiuhua.qrolesystem.modules.suit;

import lombok.Getter;
import org.bukkit.configuration.ConfigurationSection;
import org.qiuhua.qrolesystem.Main;
import org.qiuhua.qrolesystem.modules.role.RoleLevelExpData;

import java.util.*;

public class SuitData {


    @Getter
    private final String suitKey;
    @Getter
    private final ConfigurationSection config;


    /**
     * 每个数量下的套装属性
     */
    @Getter
    private final NavigableMap<Integer, List<String>> attribute = new TreeMap<>();


    public SuitData(String suitKey, ConfigurationSection config){
        this.suitKey = suitKey;
        this.config = config;
        for(String key : config.getKeys(false)){
            try {
                int count = Integer.parseInt(key);
                List<String> effects = config.getStringList(key);
                attribute.put(count, effects);
            } catch (NumberFormatException e) {
                // 忽略非数字键
                Main.logError("套装 " + suitKey + " 中有无效的数量配置 " + key + " 不是数字");
            }
        }
    }


    /**
     * 使用数量获取套装属性  会叠加
     * 例如3则会叠加套装1-3的属性
     * @param count
     * @return
     */
    public List<String> getAttribute(int count){
        List<String> allAttribute = new ArrayList<>();
        //获取所有小于等于当前装备数量的键（套装要求数量）
        for (Map.Entry<Integer, List<String>> entry : attribute.headMap(count, true).entrySet()) {
            allAttribute.addAll(entry.getValue());
        }
        return allAttribute;
    }



}
