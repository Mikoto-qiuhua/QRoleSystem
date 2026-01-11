package org.qiuhua.qrolesystem.file;

import org.bukkit.configuration.file.FileConfiguration;
import org.qiuhua.qrolesystem.file.config.*;

public class PluginConfig {

    public static StatePlaceholder statePlaceholder;
    public static AttributeConfig attribute;
    public static RoleSystemConfig roleSystem;
    public static HologramConfig hologram;
    public static DrawBowConfig drawBow;
    public static SkillReleaseConfig skillRelease;
    public static ItemSpaceConfig itemSpace;
    public static SuitConfig suit;
    public static DataConfig dataConfig;
    public static EquipSlotMapping equipSlotMapping;
    public static MessageConfig messageConfig;

    public static void reload(FileConfiguration config) {
        statePlaceholder = new StatePlaceholder(config.getConfigurationSection("StatePlaceholder"));
        attribute = new AttributeConfig(config.getConfigurationSection("Attribute"));
        roleSystem = new RoleSystemConfig(config.getConfigurationSection("RoleSystem"));
        hologram = new HologramConfig(config.getConfigurationSection("Hologram"));
        drawBow = new DrawBowConfig(config.getConfigurationSection("DrawBow"));
        skillRelease = new SkillReleaseConfig(config.getConfigurationSection("SkillRelease"));
        itemSpace = new ItemSpaceConfig(config.getConfigurationSection("ItemSpace"));
        suit = new SuitConfig(config.getConfigurationSection("Suit"));
        dataConfig = new DataConfig(config.getConfigurationSection("Database"));
        equipSlotMapping = new EquipSlotMapping(config.getConfigurationSection("EquipSlotMapping"));
        messageConfig = new MessageConfig(config.getConfigurationSection("Message"));
    }
}
