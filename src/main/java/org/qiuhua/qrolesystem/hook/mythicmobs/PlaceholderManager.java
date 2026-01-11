package org.qiuhua.qrolesystem.hook.mythicmobs;

import io.lumine.mythic.bukkit.MythicBukkit;
import io.lumine.mythic.core.skills.placeholders.Placeholder;
import io.lumine.mythic.core.skills.placeholders.PlaceholderExecutor;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.qiuhua.qrolesystem.api.Role;

public class PlaceholderManager {


    /**
     * 注册mm占位符
     */
    public static void register(){
        PlaceholderExecutor placeholderExecutor = MythicBukkit.inst().getPlaceholderManager();

        //注册一个mm占位符  第一个参数是占位符名称  meta内第一个是元数据   第二个是名称之后的字符串
        //获取角色的指定属性  <role.attribute.属性名称.角色名称>
        placeholderExecutor.register("role.attribute", Placeholder.meta(((meta, string) -> {
            String value = "0";
            //获取目标
            Entity entity = meta.getCaster().getEntity().getBukkitEntity();
            if(entity instanceof Player player){
                String roleId = null;
                String key;
                String[] parts = string.split("\\.");
                if(parts.length == 2){
                    roleId = parts[1];
                }
                key = parts[0];
                value = Role.getRoleAttribute(player, key, roleId).toString();
            }
            //要返回结果
            return value;
        })));

        //获取角色的等级  <role.level.角色名称>
        placeholderExecutor.register("role.level", Placeholder.meta(((meta, string) -> {
            String value = "0";
            //获取目标
            Entity entity = meta.getCaster().getEntity().getBukkitEntity();
            if(entity instanceof Player player){
                value = Role.getRoleLevel(player, string).toString();
            }
            //要返回结果
            return value;
        })));

        //获取角色的技能指定属性  <roleSkill.attribute.技能名称.属性名称.角色名称>
        placeholderExecutor.register("roleSkill.attribute", Placeholder.meta(((meta, string) -> {
            String value = "0";
            //获取目标
            Entity entity = meta.getCaster().getEntity().getBukkitEntity();
            if(entity instanceof Player player){
                String roleId = null;
                String[] parts = string.split("\\.");
                if(parts.length == 3){
                    roleId = parts[2];
                }
                String key = parts[1];
                String skillId = parts[0];
                value = Role.getRoleSkillAttribute(player, skillId, key, roleId).toString();
            }
            //要返回结果
            return value;
        })));

        //获取角色的技能等级  <roleSkill.level.技能名称.角色名称>
        placeholderExecutor.register("roleSkill.level", Placeholder.meta(((meta, string) -> {
            String value = "0";
            //获取目标
            Entity entity = meta.getCaster().getEntity().getBukkitEntity();
            if(entity instanceof Player player){
                String roleId = null;
                String[] parts = string.split("\\.");
                if(parts.length == 2){
                    roleId = parts[1];
                }
                String skillId = parts[0];
                value = Role.getRoleSkillLevel(player, skillId, roleId).toString();
            }
            //要返回结果
            return value;
        })));


    }
}
