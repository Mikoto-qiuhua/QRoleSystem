package org.qiuhua.qrolesystem.modules.skill;

import io.lumine.mythic.api.adapters.AbstractPlayer;
import io.lumine.mythic.api.skills.SkillMetadata;
import io.lumine.mythic.bukkit.BukkitAdapter;
import io.lumine.mythic.bukkit.MythicBukkit;
import io.lumine.mythic.core.skills.MetaSkill;
import io.lumine.mythic.core.skills.SkillCondition;
import io.lumine.mythic.core.skills.SkillString;
import io.lumine.mythic.core.skills.conditions.InvalidCondition;
import org.bukkit.entity.Player;
import org.qiuhua.qrolesystem.hook.MythicHook;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SkillMechanics {

    /**
     * 成功执行后的动作
     */
    private MetaSkill actionMetaSkill = null;

    /**
     * 条件不过执行的
     */
    private MetaSkill denyMetaSkill = null;


    private List<SkillCondition> conditions = new ArrayList<>();

    @SuppressWarnings("unchecked")
    public SkillMechanics(Map<?,?> map){
        List<String> actionSkillList = map.get("action") == null ? null : (List<String>) map.get("action");
        List<String> denySkillList = map.get("deny") == null ? null : (List<String>) map.get("deny");
        List<String> conditionList = map.get("condition") == null ? null : (List<String>) map.get("condition");

        if(actionSkillList != null && !actionSkillList.isEmpty()){
            this.actionMetaSkill = new MetaSkill(MythicBukkit.inst().getSkillManager(), null, actionSkillList);
            MythicBukkit.inst().getSkillManager().registerSkill(actionMetaSkill.getInternalName(), actionMetaSkill);
        }
        if(denySkillList != null && !denySkillList.isEmpty()){
            this.denyMetaSkill = new MetaSkill(MythicBukkit.inst().getSkillManager(), null, denySkillList);
            MythicBukkit.inst().getSkillManager().registerSkill(denyMetaSkill.getInternalName(), denyMetaSkill);
        }

        if(conditionList != null && !conditionList.isEmpty()){
            for(String s : conditionList) {
                if (s.contains("\"")) {
                    String[] split = s.split("\"");
                    int i = 0;
                    String ns = "";
                    for(String ss : split) {
                        if (i % 2 == 1) {
                            ns = ns.concat("\"" + SkillString.unparseMessageSpecialChars(ss) + "\"");
                        } else {
                            ns = ns.concat(ss);
                        }
                        ++i;
                    }
                    s = ns;
                }
                SkillCondition sc = MythicBukkit.inst().getSkillManager().getCondition(s);
                if (!(sc instanceof InvalidCondition)) {
                    this.conditions.add(sc);
                }
            }
        }
    }


    /**
     * 执行技能
     * @param player
     */
    public Boolean cast(Player player){
        String metaSkillId = actionMetaSkill.getInternalName();
        for (SkillCondition skillCondition: conditions){
            AbstractPlayer abstractPlayer = BukkitAdapter.adapt(player);
            if(!skillCondition.evaluateEntity(abstractPlayer)){
                //Main.log("条件不通过");
                if(denyMetaSkill == null){
                    return null;
                }
                metaSkillId = denyMetaSkill.getInternalName();
            }
        }
        SkillMetadata skillMetadata = MythicHook.getSkillMetadata(player, metaSkillId);
        return MythicHook.castSkill(metaSkillId, skillMetadata);
    }


    public Map.Entry<String, SkillMetadata> getSkillMetadata(Player player){
        String metaSkillId = actionMetaSkill.getInternalName();
        for (SkillCondition skillCondition: conditions){
            AbstractPlayer abstractPlayer = BukkitAdapter.adapt(player);
            if(!skillCondition.evaluateEntity(abstractPlayer)){
                //Main.log("条件不通过");
                if(denyMetaSkill == null){
                    return null;
                }
                metaSkillId = denyMetaSkill.getInternalName();
            }
        }
        return Map.entry(metaSkillId, MythicHook.getSkillMetadata(player, metaSkillId));
    }



}
