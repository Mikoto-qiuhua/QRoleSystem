package org.qiuhua.qrolesystem.file.config;

import lombok.Getter;
import org.bukkit.configuration.ConfigurationSection;

public class SkillReleaseConfig {
    @Getter
    private final boolean enable;
    @Getter
    private final boolean useArms;

    public SkillReleaseConfig(ConfigurationSection section) {
        this.enable = section.getBoolean("enable", true);
        this.useArms = section.getBoolean("useArms", true);
    }

}
