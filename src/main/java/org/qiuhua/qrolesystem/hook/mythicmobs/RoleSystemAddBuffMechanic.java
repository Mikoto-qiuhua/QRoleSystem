package org.qiuhua.qrolesystem.hook.mythicmobs;

import io.lumine.mythic.api.adapters.AbstractEntity;
import io.lumine.mythic.api.config.MythicLineConfig;
import io.lumine.mythic.api.skills.ITargetedEntitySkill;
import io.lumine.mythic.api.skills.SkillMetadata;
import io.lumine.mythic.api.skills.SkillResult;
import io.lumine.mythic.api.skills.placeholders.PlaceholderInt;
import io.lumine.mythic.api.skills.placeholders.PlaceholderString;
import org.bukkit.Bukkit;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.qiuhua.qrolesystem.Main;
import org.qiuhua.qrolesystem.modules.buff.BuffData;
import org.qiuhua.qrolesystem.modules.buff.BuffManager;
import org.qiuhua.qrolesystem.playerdata.PlayerData;
import org.qiuhua.qrolesystem.playerdata.PlayerDataManager;

import java.util.*;

public class RoleSystemAddBuffMechanic implements ITargetedEntitySkill {

    //是否全局buff
    private final PlaceholderString isAllPlaceholder;

    //buff内部id
    private final String buffId;

    //buff展示名称
    private final PlaceholderString buffNamePlaceholder;

    //buff属性信息
    private final PlaceholderString buffInfoPlaceholder;

    //buff持续时间
    private final PlaceholderInt timePlaceholder;

    private final MythicLineConfig mlc;

    public RoleSystemAddBuffMechanic(MythicLineConfig mlc) {
        this.isAllPlaceholder = mlc.getPlaceholderString("isAll", "false");
        this.buffId = mlc.getString("id", "null");
        this.timePlaceholder = mlc.getPlaceholderInteger("time", 20);
        this.buffInfoPlaceholder = mlc.getPlaceholderString("info", "");
        this.buffNamePlaceholder = mlc.getPlaceholderString("name", null);
        this.mlc = mlc;
    }

    @Override
    public SkillResult castAtEntity(SkillMetadata skillMetadata, AbstractEntity abstractEntity){
        boolean isAll = Boolean.parseBoolean(this.isAllPlaceholder.get(skillMetadata, abstractEntity));
        String name;
        if(this.buffNamePlaceholder == null){
            name = this.buffId;
        }else {
            name = this.buffNamePlaceholder.get(skillMetadata, abstractEntity);
        }
        String info = this.buffInfoPlaceholder.get(skillMetadata, abstractEntity);
        Integer time = this.timePlaceholder.get(skillMetadata, abstractEntity);
        // 使用逗号分割字符串
        String[] parts = info.split(",\\s*");
        // 转换为列表
        List<String> buffList = new ArrayList<>(Arrays.asList(parts));
        Map<String, Object> data = new HashMap<>();
        data.put("isAll", isAll);
        mlc.entrySet().forEach((stringStringEntry -> {
            String key = stringStringEntry.getKey();
            if(key.equalsIgnoreCase("buffId") || key.equalsIgnoreCase("buffName") || key.equalsIgnoreCase("info") || key.equalsIgnoreCase("isAll")|| key.equalsIgnoreCase("time")){
                return;
            }
            data.put(key, PlaceholderString.of(stringStringEntry.getValue()).get(skillMetadata, abstractEntity));
        }));

        BuffData buffData = new BuffData(buffId, name, buffList, time, data);
        if(abstractEntity.getBukkitEntity() instanceof Player player){
            if (isAll){
                Bukkit.getScheduler().runTask(Main.plugin, ()->{
                    BuffManager.addBuff(player, buffId, buffData);
                });
            }else {
                PlayerData playerData = PlayerDataManager.getPlayerData(player);
                Bukkit.getScheduler().runTask(Main.plugin, ()->{
                    BuffManager.addBuff(player, buffId, buffData, playerData.getUseRoleData().getRoleId());
                });
            }
        }else {
            Bukkit.getScheduler().runTask(Main.plugin, ()->{
                BuffManager.addBuff((LivingEntity) abstractEntity.getBukkitEntity(), buffId, buffData);
            });
        }
        return SkillResult.SUCCESS;
    }




}
