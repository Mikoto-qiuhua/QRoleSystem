package org.qiuhua.qrolesystem.file.config;

import lombok.Getter;
import org.bukkit.configuration.ConfigurationSection;

public class AttributeConfig {
    @Getter
    private final String type;
    @Getter
    private final String baseHealthKey;
    @Getter
    private final double baseHealth;

    public AttributeConfig(ConfigurationSection section) {
        this.type = section.getString("type", "AttributeSystem");
        this.baseHealthKey = section.getString("baseHealthKey", "生命上限");
        this.baseHealth = section.getDouble("baseHealth", 20.0);
    }

}
