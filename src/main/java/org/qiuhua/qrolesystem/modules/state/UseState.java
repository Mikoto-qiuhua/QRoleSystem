package org.qiuhua.qrolesystem.modules.state;


import org.qiuhua.qrolesystem.file.PluginConfig;

public enum UseState {
    Activate(PluginConfig.statePlaceholder.getActivate()),
    Rest(PluginConfig.statePlaceholder.getRest());

    private final String chineseName;

    UseState(String chineseName) {
        this.chineseName = chineseName;
    }

    @Override
    public String toString() {
        return chineseName;
    }
}
