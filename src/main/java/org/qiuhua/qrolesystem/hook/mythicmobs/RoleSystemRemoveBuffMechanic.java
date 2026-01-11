package org.qiuhua.qrolesystem.hook.mythicmobs;

import io.lumine.mythic.api.adapters.AbstractEntity;
import io.lumine.mythic.api.config.MythicLineConfig;
import io.lumine.mythic.api.skills.ITargetedEntitySkill;
import io.lumine.mythic.api.skills.SkillMetadata;
import io.lumine.mythic.api.skills.SkillResult;
import io.lumine.mythic.api.skills.placeholders.PlaceholderString;
import org.bukkit.Bukkit;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.qiuhua.qrolesystem.Main;
import org.qiuhua.qrolesystem.modules.buff.BuffManager;
import org.qiuhua.qrolesystem.playerdata.PlayerData;
import org.qiuhua.qrolesystem.playerdata.PlayerDataManager;

public class RoleSystemRemoveBuffMechanic implements ITargetedEntitySkill {

    //是否全局buff
    private final PlaceholderString isAllPlaceholder;

    //buff内部id
    private final String buffId;


    public RoleSystemRemoveBuffMechanic(MythicLineConfig mlc) {
        this.isAllPlaceholder = mlc.getPlaceholderString("isAll", "false");
        this.buffId = mlc.getString("id", null);
    }

    @Override
    public SkillResult castAtEntity(SkillMetadata skillMetadata, AbstractEntity abstractEntity){
        boolean isAll = Boolean.parseBoolean(this.isAllPlaceholder.get(skillMetadata, abstractEntity));
        if(abstractEntity.getBukkitEntity() instanceof Player player){
            PlayerData playerData = PlayerDataManager.getPlayerData(player);
            if (isAll){
                Bukkit.getScheduler().runTask(Main.plugin, ()->{
                    BuffManager.removeBuff(player, buffId);
                });
            }else {
                Bukkit.getScheduler().runTask(Main.plugin, ()->{
                    BuffManager.removeBuff(player, buffId, playerData.getUseRoleData().getRoleId());
                });
            }
        }else {
            Bukkit.getScheduler().runTask(Main.plugin, ()->{
                BuffManager.removeBuff((LivingEntity) abstractEntity.getBukkitEntity(), buffId);
            });
            BuffManager.removeBuff((LivingEntity) abstractEntity.getBukkitEntity(), buffId);
        }
        return SkillResult.SUCCESS;
    }




}
