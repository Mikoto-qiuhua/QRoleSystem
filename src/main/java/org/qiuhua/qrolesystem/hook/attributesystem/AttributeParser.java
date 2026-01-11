package org.qiuhua.qrolesystem.hook.attributesystem;

import org.bukkit.configuration.file.FileConfiguration;
import org.qiuhua.qrolesystem.Main;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Collectors;

public class AttributeParser {

    private static volatile List<String> attributeNames = Collections.emptyList();
    private static volatile Pattern fullPattern;

    public static synchronized void reload(FileConfiguration config) {
        List<String> names = config.getStringList("AttributeParser.name");
        if (names.isEmpty()) {
            throw new IllegalArgumentException("AttributeParser.name 配置不能为空");
        }

        attributeNames = new ArrayList<>(names);
        String nameRegex = attributeNames.stream()
                .map(Pattern::quote)
                .collect(Collectors.joining("|"));

        // 增强版正则表达式，支持更多格式
        fullPattern = Pattern.compile(
                "(?:&[0-9a-fk-orx]|§[0-9a-fk-orx]|§x(?:§[0-9a-f]){6})?" + // 支持 & 和 § 两种颜色前缀
                        "\\s*" +                                                  // 可选空格
                        "(" + nameRegex + ")" +                                   // 第1组：属性名
                        "\\s*" +                                                  // 可选空格
                        "[:：]?" +                                                // 可选冒号（中英文）
                        "\\s*" +                                                  // 可选空格
                        "([+-]?\\d+\\.?\\d*%?)" +                                // 第2组：数值（含正负号和百分比）
                        "(?:\\s|$)"                                               // 确保值后是空格或行尾
        );
    }

    public static Map<String, String> extractAttributes(List<String> lines) {
        Map<String, Double> sumResult = new HashMap<>();
        Map<String, Boolean> isPercentageMap = new HashMap<>();

        for (String line : lines) {
            if (line == null || line.trim().isEmpty()) {
                continue;
            }

            Matcher matcher = fullPattern.matcher(line);
            if (!matcher.find()) {
                Main.log("未匹配行: " + line);
                continue;
            }

            try {
                String rawName = matcher.group(1);
                String valueStr = matcher.group(2);

                if (rawName == null || valueStr == null) {
                    Main.log("匹配组缺失 - 行: " + line);
                    continue;
                }

                // 深度清理属性名
                String cleanName = rawName
                        .replaceAll("[&§][0-9a-fk-orx]", "")  // 移除所有颜色代码
                        .replaceAll("[:：]", "")              // 移除冒号
                        .replaceAll("\\s+", " ")             // 合并多余空格
                        .trim();

                if (cleanName.isEmpty()) {
                    Main.log("解析后属性名为空 - 原始: " + rawName);
                    continue;
                }

                // 解析数值（增强版）
                boolean isPercentage = valueStr.contains("%");
                double value;
                try {
                    value = Double.parseDouble(
                            valueStr.replace("%", "")
                                    .replace("+", "")  // 移除+号
                    );
                } catch (NumberFormatException e) {
                    Main.log("数值解析失败: " + valueStr + " in: " + line);
                    continue;
                }

                // 类型一致性检查
                if (isPercentageMap.containsKey(cleanName)) {
                    if (isPercentageMap.get(cleanName) != isPercentage) {
                        Main.log("属性类型冲突: " + cleanName +
                                " 已存在类型: " + (isPercentageMap.get(cleanName) ? "百分比" : "数值") +
                                " 新值类型: " + (isPercentage ? "百分比" : "数值"));
                        continue;
                    }
                }

                // 合并结果
                sumResult.merge(cleanName, value, Double::sum);
                isPercentageMap.put(cleanName, isPercentage);

            } catch (Exception e) {
                Main.logError("处理属性行异常 [" + line + "]: " + e.toString());
            }
        }

        // 智能格式化结果
        Map<String, String> finalResult = new LinkedHashMap<>();
        sumResult.forEach((name, value) -> {
            String formattedValue = isPercentageMap.get(name)
                    ? String.format("%.2f%%", value)  // 百分比保留一位小数
                    : (value % 1 == 0                 // 检查是否为整数
                    ? String.format("%d", value.longValue())  // 转为整数输出
                    : String.format("%.2f", value));          // 小数保留一位
            finalResult.put(name, formattedValue);
        });

        return finalResult;
    }




    /**
     * 提取列表中的技能和技能等级
     * @param lines 可能存在技能等级的列表
     * @param skillIdList 技能id列表
     * @return
     */
    public static Map<String, Integer> extractSkillLevel(List<String> lines, List<String> skillIdList) {
        // 防御性检查
        if (lines == null || skillIdList == null) {
            return Collections.emptyMap();
        }

        // 构建技能名称正则
        String nameRegex = skillIdList.stream()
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

        Map<String, Integer> result = new HashMap<>();

        for (String line : lines) {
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
                        Main.log("解析后技能名为空 - 原始: " + rawName);
                        continue;
                    }

                    // 解析等级（允许正负值）
                    int level = Integer.parseInt(valueStr.replace("+", ""));
                            result.merge(cleanName, level, Integer::sum);

                } catch (NumberFormatException e) {
                    Main.log("技能等级解析失败 [" + line + "]: " + e.getMessage());
                } catch (Exception e) {
                    Main.logError("处理技能行异常 [" + line + "]: " + e.toString());
                }
            }
        }

        return result;
    }





}
