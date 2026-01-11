package org.qiuhua.qrolesystem.file.config;

import lombok.Getter;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.qiuhua.qrolesystem.Main;
import org.qiuhua.qrolesystem.utils.StringTool;
import priv.seventeen.artist.arcartx.core.ui.adapter.ArcartXUI;

import java.util.Map;

public class MessageConfig {
    @Getter
    private final String roleNotUnlocked;
    @Getter
    private final String roleUse;
    @Getter
    private final String roleQuit;
    @Getter
    private final String roleUseMax;
    @Getter
    private final String roleEquip;
    @Getter
    private final String skillUpLevel;
    @Getter
    private final String skillUpLevelFailLevel;
    @Getter
    private final String skillUpLevelFailRole;
    @Getter
    private final String skillUpLevelFailPoints;
    @Getter
    private final String skillUpLevelFailCondition;
    @Getter
    private final String skillUpLevelFailItem;
    @Getter
    private final String skillUpLevelFailMoney;
    @Getter
    private final String skillReduceLevel;
    @Getter
    private final String skillReduceLevelFail;
    @Getter
    private final String roleQuitLast;

    public MessageConfig(ConfigurationSection section) {
        this.roleEquip = section.getString("roleEquip", null);
        this.skillUpLevelFailMoney = section.getString("skillUpLevelFail-Money", null);
        this.skillUpLevelFailItem = section.getString("skillUpLevelFail-Item", null);
        this.skillUpLevelFailCondition = section.getString("skillUpLevelFail-Condition", null);
        this.skillUpLevelFailPoints = section.getString("skillUpLevelFail-Points", null);
        this.skillUpLevelFailRole = section.getString("skillUpLevelFail-Role", null);
        this.skillUpLevelFailLevel = section.getString("skillUpLevelFail-Level", null);
        this.skillUpLevel = section.getString("skillUpLevel", null);
        this.roleUseMax = section.getString("roleUseMax", null);
        this.roleQuit = section.getString("roleQuit", null);
        this.roleUse = section.getString("roleUse", null);
        this.roleNotUnlocked = section.getString("roleNotUnlocked", null);
        this.skillReduceLevelFail = section.getString("skillReduceLevelFail", null);
        this.skillReduceLevel = section.getString("skillReduceLevel", null);
        this.roleQuitLast = section.getString("roleQuitLast", null);
    }




    public static void sendMessage(Player player, ArcartXUI arcartXUI, String meg){
        if(meg == null || meg.isEmpty()) return;
        meg = StringTool.papiString(player, meg);
        arcartXUI.sendPacket(player, "RoleSystemMessagePacket", Map.of(
                "meg", meg
        ));
    }


}
