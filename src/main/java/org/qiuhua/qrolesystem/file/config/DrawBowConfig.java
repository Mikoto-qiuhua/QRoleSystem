package org.qiuhua.qrolesystem.file.config;

import lombok.Getter;
import org.bukkit.configuration.ConfigurationSection;

public class DrawBowConfig {
    @Getter
    private final boolean enable;
    @Getter
    private final boolean useArms;
    @Getter
    private final double maxForce;

    public DrawBowConfig(ConfigurationSection section) {
        this.enable = section.getBoolean("enable", true);
        this.useArms = section.getBoolean("useArms", true);
        this.maxForce = section.getDouble("maxForce", 10.0);
    }
}
