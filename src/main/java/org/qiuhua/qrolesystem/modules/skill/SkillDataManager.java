package org.qiuhua.qrolesystem.modules.skill;

import org.bukkit.configuration.ConfigurationSection;
import org.qiuhua.qrolesystem.Main;
import org.qiuhua.qrolesystem.file.FileManager;

import java.util.concurrent.ConcurrentHashMap;

public class SkillDataManager {

    /**
     * 这个存储的是技能内的mm机制
     */
    public static final ConcurrentHashMap<String, SkillData> allSkillDataMap = new ConcurrentHashMap<>();


    public static void register(){
        allSkillDataMap.clear();
        FileManager.skillFileConfiguration.forEach((s, fileConfiguration) -> {
            ConfigurationSection configurationSection = fileConfiguration.getConfigurationSection("Skill");
            if(configurationSection != null){
                SkillData skillData = new SkillData(s, configurationSection);
                allSkillDataMap.put(s, skillData);
            }
        });
        Main.plugin.getLogger().info("已注册技能 " + allSkillDataMap.size() + " 个");
    }




}
