package org.qiuhua.qrolesystem.modules.custombar;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.qiuhua.qrolesystem.Main;
import org.qiuhua.qrolesystem.api.event.RoleCustomBarDeductEvents;
import org.qiuhua.qrolesystem.api.event.RoleCustomBarRecoverEvents;
import org.qiuhua.qrolesystem.modules.role.RoleData;
import org.qiuhua.qrolesystem.utils.StringTool;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public class CustomBarData {


    @Getter
    private final String id;
    @Getter
    private final ConfigurationSection config;

    /**
     * 最大值
     */
    private final String valueMax;

    /**
     * 每秒恢复的值
     */
    private final String recover;

    /**
     * 是否可以后台恢复
     */
    @Getter
    private final Boolean backstage;


    /**
     * 额外提供的值
     */
    @Getter
    private ConcurrentHashMap<String, Double> extraValueMap = new ConcurrentHashMap<>();

    /**
     * 当前值
     */
    @Getter
    @Setter
    private Double value = 0.0;

    private final RoleData roleData;

    public CustomBarData(String id, ConfigurationSection config, RoleData roleData){
        this.config = config;
        this.id = id;
        this.valueMax = config.getString("valueMax");
        this.recover = config.getString("recover");
        this.backstage = config.getBoolean("backstage");
        this.roleData = roleData;
    }


    /**
     * 恢复当前的机制条值
     * @param player
     */
    public void recoverValue(Player player){
        Double valueMax = getValueMax(player);
        Double recover = getRecoverValue(player);
        if(recover == 0) return;
        double newValue = value + recover;
        //处理恢复（正数）情况：不能超过 valueMax
        if(recover >= 0) {
            if(value.equals(valueMax)) return;
            newValue = Math.min(newValue, valueMax);
        }else{// 处理扣除（负数）情况：不能低于 0
            if(newValue == 0) return;
            newValue = Math.max(newValue, 0);
        }
        RoleCustomBarRecoverEvents roleCustomBarRecoverEvents = new RoleCustomBarRecoverEvents(player, roleData, this, newValue, valueMax);
        Bukkit.getServer().getPluginManager().callEvent(roleCustomBarRecoverEvents);
        if(roleCustomBarRecoverEvents.isCancelled()) return;
        this.value = newValue;
        Main.log("当前角色 " + roleData.getRoleId() + " 机制条 " + this.id + " : " + value +"/" + valueMax);
    }




    /**
     * 恢复当前的机制条值
     * @param player
     */
    public void recoverValue(Player player, Double value){
        Double valueMax = getValueMax(player);
        if(value == 0) return;
        double newValue = this.value + value;
        //处理恢复（正数）情况：不能超过 valueMax
        if(value >= 0) {
            if(this.value.equals(valueMax)) return;
            newValue = Math.min(newValue, valueMax);
        }else{// 处理扣除（负数）情况：不能低于 0
            if(newValue == 0) return;
            newValue = Math.max(newValue, 0);
        }
        RoleCustomBarRecoverEvents roleCustomBarRecoverEvents = new RoleCustomBarRecoverEvents(player, roleData, this, newValue, valueMax);
        Bukkit.getServer().getPluginManager().callEvent(roleCustomBarRecoverEvents);
        if(roleCustomBarRecoverEvents.isCancelled()) return;
        this.value = newValue;
        Main.log("当前角色 " + roleData.getRoleId() + " 机制条 " + this.id + " : " + this.value +"/" + valueMax);
    }






    /**
     * 获取当前机制条的最大值
     * @param player
     * @return
     */
    public Double getValueMax(Player player){
        String string = valueMax;
        if(isDouble(string)){
            return Double.parseDouble(string);
        }
        //处理变量
        if(string.contains("%")){
            string = StringTool.papiString(player, string);
            if(isDouble(string)){
                return Double.parseDouble(string);
            }
        }
        //创建批量替换占位符
        Map<String, String> replacements = new HashMap<>();
        roleData.getAttributesDataMap().forEach((key, value) -> {
            Double result = value.result(roleData.getLevel());
            String newKey = "{" + key + "}";
            replacements.put(newKey, result.toString());
        });
        string = StringTool.replacePlaceholders(string, replacements);
        if(isDouble(string)){
            return Double.parseDouble(string) +
                    extraValueMap.values()
                            .stream()
                            .filter(Objects::nonNull) // 过滤掉 null
                            .mapToDouble(Double::doubleValue)
                            .sum();
        }
        return 0.0;
    }


    /**
     * 获取当前机制条的恢复值
     * @param player
     * @return
     */
    public Double getRecoverValue(Player player){
        String string = recover;
        if(isDouble(string)){
            return Double.parseDouble(string);
        }
        //处理变量
        if(string.contains("%")){
            string = StringTool.papiString(player, string);
            if(isDouble(string)){
                return Double.parseDouble(string);
            }
        }
        //创建批量替换占位符
        Map<String, String> replacements = new HashMap<>();
        roleData.getAttributesDataMap().forEach((key, value) -> {
            Double result = value.result(roleData.getLevel());
            String newKey = "{" + key + "}";
            replacements.put(newKey, result.toString());
        });
        string = StringTool.replacePlaceholders(string, replacements);
        if(isDouble(string)){
            return Double.parseDouble(string);
        }
        return 0.0;
    }


    /**
     * 扣除值
     * @param value
     * @return
     */
    public Boolean deduct(Double value, Player player) {
        // 值为0时直接返回成功
        if (value == null || value == 0) {
            return true;
        }
        // 计算新值
        double newValue = this.value + value; // 加法自动处理正负（+正数=增加，+负数=减少）
        Double valueMax = getValueMax(player);
        // 检查上限（value为正时）
        if (value > 0 && newValue > valueMax) {
            return false;
        }
        // 检查下限（value为负时）
        if (value < 0 && newValue < 0) {
            return false;
        }

        RoleCustomBarDeductEvents roleCustomBarDeductEvents = new RoleCustomBarDeductEvents(player, roleData, this, newValue, valueMax);
        Bukkit.getPluginManager().callEvent(roleCustomBarDeductEvents);
        if(!roleCustomBarDeductEvents.isCancelled()){
            // 更新值
            this.value = newValue;
        }

        return true;
    }

    /**
     * 是否可以扣除
     * @param value
     * @return
     */
    public Boolean isDeduct(Double value, Player player) {
        // 值为0时直接返回成功
        if (value == null || value == 0) {
            return true;
        }
        // 计算新值
        double newValue = this.value + value; // 加法自动处理正负（+正数=增加，+负数=减少）
        Double valueMax = getValueMax(player);
        // 检查上限（value为正时）
        if (value > 0 && newValue > valueMax) {
            return false;
        }
        // 检查下限（value为负时）
        if (value < 0 && newValue < 0) {
            return false;
        }
        return true;
    }






    private boolean isDouble(String str){
        try {
            Double.parseDouble(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }











}
