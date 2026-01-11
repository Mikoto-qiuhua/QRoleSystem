package org.qiuhua.qrolesystem.file.config;

import lombok.Getter;
import org.bukkit.configuration.ConfigurationSection;

public class RoleSystemConfig {
    @Getter
    private final int maxPerson;
    @Getter
    private final long switchInterval;
    @Getter
    private final Boolean buttonSwitch;
    @Getter
    private final Boolean hudEnable;


    public RoleSystemConfig(ConfigurationSection section) {
        this.maxPerson = section.getInt("MaxPerson", 1);
        this.switchInterval = section.getLong("SwitchInterval", 500);
        this.buttonSwitch = section.getBoolean("buttonSwitch", true);
        this.hudEnable = section.getBoolean("hudEnable", true);
    }

}
