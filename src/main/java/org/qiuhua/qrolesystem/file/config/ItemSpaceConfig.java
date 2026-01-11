package org.qiuhua.qrolesystem.file.config;

import lombok.Getter;
import org.bukkit.configuration.ConfigurationSection;

public class ItemSpaceConfig {
    @Getter
    private final boolean enable;
    @Getter
    private final String permissions;
    @Getter
    private final String spaceId;

    public ItemSpaceConfig(ConfigurationSection section) {
        this.enable = section.getBoolean("enable", false);
        this.permissions = section.getString("permissions", "QRoleSystem.ItemSpace");
        this.spaceId = section.getString("spaceId", "普通仓库");
    }
}
