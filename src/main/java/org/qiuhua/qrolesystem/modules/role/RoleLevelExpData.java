package org.qiuhua.qrolesystem.modules.role;

import lombok.Getter;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.qiuhua.qrolesystem.hook.KetherFactoryHook;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class RoleLevelExpData {

    /**
     * 这个等级数据的等级
     */
    @Getter
    private final Integer level;

    /**
     * 对应的配置
     */
    @Getter
    private final ConfigurationSection config;

    /**
     * 每级需要的经验
     */
    @Getter
    private final Integer exp;

    private final String condition;

    private final List<String> action = new ArrayList<>();

    private final RoleData roleData;


    public RoleLevelExpData(ConfigurationSection config, Integer level, RoleData roleData){
        this.level = level;
        this.config = config;
        this.exp = config.getInt("exp", 10);
        this.condition = config.getString("condition", "");
        List<String> list = config.getStringList("action").stream()
                .map(s -> s.replace("{role}", roleData.getRoleId()))
                .toList();
        this.action.addAll(list);
        this.roleData = roleData;
    }

    /**
     * 检查升级条件是否满足
     */
    public Boolean checkCondition(Player player) {
        if(condition == null || condition.isEmpty()) return true;
        return (Boolean) KetherFactoryHook.parseKether(condition, player,new HashMap<>()).getNow(null);
    }

    /**
     * 执行升级动作
     * @param player
     */
    public void runActions(Player player){
        KetherFactoryHook.parseKether(action, player, new HashMap<>());
    }




}
