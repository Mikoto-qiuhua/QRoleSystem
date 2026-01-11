package org.qiuhua.qrolesystem.modules.state;


import org.qiuhua.qrolesystem.file.PluginConfig;

public enum UnlockedState {
    NotUnlocked(PluginConfig.statePlaceholder.getNotUnlocked()),
    Unlocked(PluginConfig.statePlaceholder.getUnlocked());

    private final String chineseName;

    UnlockedState(String chineseName) {
        this.chineseName = chineseName;
    }

    @Override
    public String toString() {
        return chineseName;
    }
}
