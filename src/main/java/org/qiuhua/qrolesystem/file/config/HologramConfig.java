package org.qiuhua.qrolesystem.file.config;

import lombok.Getter;
import org.bukkit.configuration.ConfigurationSection;
import org.qiuhua.qrolesystem.utils.StringTool;

public class HologramConfig {
    @Getter
    private final boolean enable;
    @Getter
    private final String health;
    @Getter
    private final String buffStar;
    @Getter
    private final String buffEnd;

    public HologramConfig(ConfigurationSection section) {
        this.enable = section.getBoolean("enable", true);
        this.health = StringTool.colorCodeConversion(section.getString("health", "&f{text}"));
        this.buffStar = StringTool.colorCodeConversion(section.getString("buffStar", "&f{text}"));
        this.buffEnd = StringTool.colorCodeConversion(section.getString("buffEnd", "&f{text}"));
    }



}
