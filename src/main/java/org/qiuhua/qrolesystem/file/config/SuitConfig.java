package org.qiuhua.qrolesystem.file.config;

import lombok.Getter;
import org.bukkit.configuration.ConfigurationSection;
import org.qiuhua.qrolesystem.utils.StringTool;

public class SuitConfig {
    @Getter
    private final boolean enable;

    public SuitConfig(ConfigurationSection section) {
        this.enable = section.getBoolean("enable", true);
    }
}
