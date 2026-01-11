package org.qiuhua.qrolesystem.file.config;

import lombok.Getter;
import org.bukkit.configuration.ConfigurationSection;


public class DataConfig {
    @Getter
    private final String databaseType;
    @Getter
    private final String dataBaseName;
    @Getter
    private final String username;
    @Getter
    private final String password;
    @Getter
    private final int port;
    @Getter
    private final String ip;
    @Getter
    private final int autoSave;
    @Getter
    private final int loadDelay;

    public DataConfig(ConfigurationSection section){
        databaseType = section.getString("type");
        dataBaseName = section.getString("dataBaseName");
        username = section.getString("username");
        password = section.getString("password");
        port = section.getInt("port");
        ip = section.getString("ip");
        autoSave = section.getInt("autoSave");
        loadDelay = section.getInt("loadDelay");
    }


}
