package org.qiuhua.qrolesystem.modules.suit;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.qiuhua.qrolesystem.Main;
import org.qiuhua.qrolesystem.api.condition.ICondition;
import org.qiuhua.qrolesystem.file.FileManager;
import org.qiuhua.qrolesystem.file.PluginConfig;


import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class Suit {

    public static ConcurrentHashMap<String, SuitData> allSuitData = new ConcurrentHashMap<>();

    public static void register(){
        allSuitData.clear();
        if(!PluginConfig.suit.isEnable()) return;
        for (String suitKey : FileManager.suit.getKeys(false)){
            ConfigurationSection section = FileManager.suit.getConfigurationSection(suitKey);
            if(section != null ){
                allSuitData.put(suitKey, new SuitData(suitKey ,section));
            }
        }
        Main.plugin.getLogger().info("套装数据加载 " + allSuitData.size() + " 个");
    }


    /**
     * 使用套装名称和数量获取套装属性列表
     * 如果没有就返回空
     * @param suitKey
     * @param value
     * @return
     */
    public static List<String> getSuitAttribute(String suitKey, Integer value){
        List<String> list = new ArrayList<>();
        if(allSuitData.containsKey(suitKey)){
            SuitData suitData = allSuitData.get(suitKey);
            list.addAll(suitData.getAttribute(value));
        }
        return list;

    }

    /**
     * 提取列表中的套装数量
     * @param loreList 可能存在套装的lore列表
     * @return
     */
    public static Map<String, Integer> getTag(List<String> loreList) {
        List<String> suitIdList = new ArrayList<>(allSuitData.keySet());
        Map<String, Integer> result = new HashMap<>();
        // 防御性检查
        if (loreList == null || suitIdList.isEmpty()) {
            return result;
        }
        // 构建技能名称正则
        String nameRegex = suitIdList.stream()
                .filter(Objects::nonNull)
                .map(Pattern::quote)
                .collect(Collectors.joining("|"));

        // 构建完整正则（与extractAttributes一致）
        Pattern fullPattern = Pattern.compile(
                "(?:&[0-9a-fk-orx]|§[0-9a-fk-orx]|§x(?:§[0-9a-f]){6})?" + // 支持 & 和 § 两种颜色前缀
                        "\\s*" +                                                  // 可选空格
                        "(" + nameRegex + ")" +                                   // 第1组：属性名
                        "\\s*" +                                                  // 可选空格
                        "[:：]?" +                                                // 可选冒号（中英文）
                        "\\s*" +                                                  // 可选空格
                        "([+-]?\\d+\\.?\\d*%?)" +                                // 第2组：数值（含正负号和百分比）
                        "(?:\\s|$)"                                               // 确保值后是空格或行尾
        );

        for (String line : loreList) {
            if (line == null || line.trim().isEmpty()) {
                continue;
            }

            Matcher matcher = fullPattern.matcher(line);
            if (matcher.find()) {
                try {
                    // 安全获取匹配组
                    String rawName = matcher.group(1);
                    String valueStr = matcher.group(2);

                    if (rawName == null || valueStr == null) {
                        Main.log("技能匹配组缺失 - 行: " + line);
                        continue;
                    }

                    // 清理技能名（与extractAttributes一致）
                    String cleanName = rawName
                            .replaceAll("[&§][0-9a-fk-orx]", "")
                            .replaceAll("[:：]", "")
                            .trim();

                    if (cleanName.isEmpty()) {
                        Main.log("解析后套装名为空 - 原始: " + rawName);
                        continue;
                    }

                    // 解析等级（允许正负值）
                    int level = Integer.parseInt(valueStr.replace("+", ""));
                    result.merge(cleanName, level, Integer::sum);

                } catch (NumberFormatException e) {
                    Main.log("套装解析失败 [" + line + "]: " + e.getMessage());
                } catch (Exception e) {
                    Main.logError("处理套装行异常 [" + line + "]: " + e);
                }
            }
        }

        return result;
    }



}
