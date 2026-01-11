package org.qiuhua.qrolesystem.file.config;

import lombok.Getter;
import org.bukkit.configuration.ConfigurationSection;
import org.qiuhua.qrolesystem.utils.StringTool;

public class StatePlaceholder {
    @Getter
    private final String notUnlocked;
    @Getter
    private final String unlocked;
    @Getter
    private final String activate;
    @Getter
    private final String rest;
    @Getter
    private final String death;
    @Getter
    private final String alive;
    @Getter
    private final String testUnlocked;

    public StatePlaceholder(ConfigurationSection section) {
        this.notUnlocked = StringTool.colorCodeConversion(section.getString("notUnlocked", "&f未解锁"));
        this.unlocked = StringTool.colorCodeConversion(section.getString("unlocked", "&f已解锁"));
        this.testUnlocked = StringTool.colorCodeConversion(section.getString("testUnlocked", "&f试用解锁"));
        this.activate = StringTool.colorCodeConversion(section.getString("activate", "&f上场"));
        this.rest = StringTool.colorCodeConversion(section.getString("rest", "&f下场"));
        this.death = StringTool.colorCodeConversion(section.getString("death", "&f死亡"));
        this.alive = StringTool.colorCodeConversion(section.getString("alive", "&f存活"));
    }

}
