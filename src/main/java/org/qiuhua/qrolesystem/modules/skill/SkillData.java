package org.qiuhua.qrolesystem.modules.skill;

import lombok.Getter;
import org.bukkit.configuration.ConfigurationSection;

import org.qiuhua.qrolesystem.Main;

import java.util.*;

/**
 * 这个存储的是技能内的mm机制
 */
public class SkillData {

    @Getter
    private final String id;

    @Getter
    private final ConfigurationSection config;

    /**
     * 存储主要技能机制的列表
     */
    @Getter
    private final List<SkillMechanics> skillMechanicsList = new ArrayList<>();

    /**
     * 存储技能在冷却时的技能列表
     */
    @Getter
    private final List<SkillMechanics> cooldownsMechanicsList = new ArrayList<>();

    /**
     * 存储技能在冷却完成后的机制列表
     */
    @Getter
    private final List<SkillMechanics> finallyMechanicsList = new ArrayList<>();



    public SkillData(String id, ConfigurationSection config){
        this.id = id;
        this.config = config;
        //加载技能配置
        List<Map<?,?>> skillMechanicsList = config.getMapList("mechanics");
        skillMechanicsList.forEach(map -> {
            SkillMechanics skillMechanics = new SkillMechanics(map);
            this.skillMechanicsList.add(skillMechanics);
        });
        List<Map<?,?>> cooldownsMechanicsList = config.getMapList("cooldowns");
        cooldownsMechanicsList.forEach(map -> {
            SkillMechanics skillMechanics = new SkillMechanics(map);
            this.cooldownsMechanicsList.add(skillMechanics);
        });
        List<Map<?,?>> finallyMechanicsList = config.getMapList("finally");
        finallyMechanicsList.forEach(map -> {
            SkillMechanics skillMechanics = new SkillMechanics(map);
            this.finallyMechanicsList.add(skillMechanics);
        });

        Main.log("加载技能 " + id + " 机制数据 " + (this.cooldownsMechanicsList.size() + this.skillMechanicsList.size() + this.finallyMechanicsList.size()) + " 个");
    }









}
