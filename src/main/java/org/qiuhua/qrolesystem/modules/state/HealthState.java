package org.qiuhua.qrolesystem.modules.state;

import org.qiuhua.qrolesystem.file.PluginConfig;

public enum HealthState {
    Death(PluginConfig.statePlaceholder.getDeath()),
    Alive(PluginConfig.statePlaceholder.getAlive());

    private final String chineseName;

    HealthState(String chineseName) {
        this.chineseName = chineseName;
    }

    @Override
    public String toString() {
        return chineseName;
    }
}
