package org.qiuhua.qrolesystem.hook;

import com.google.common.collect.Lists;
import io.lumine.mythic.api.adapters.AbstractEntity;
import io.lumine.mythic.api.adapters.AbstractLocation;
import io.lumine.mythic.api.mobs.GenericCaster;
import io.lumine.mythic.api.skills.Skill;
import io.lumine.mythic.api.skills.SkillCaster;
import io.lumine.mythic.api.skills.SkillMetadata;
import io.lumine.mythic.bukkit.BukkitAdapter;
import io.lumine.mythic.bukkit.MythicBukkit;
import io.lumine.mythic.core.adapters.VirtualEntity;
import io.lumine.mythic.core.players.PlayerData;
import io.lumine.mythic.core.skills.SkillMetadataImpl;
import io.lumine.mythic.core.skills.SkillTriggers;
import io.lumine.mythic.core.skills.projectiles.ProjectileBulletType;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Server;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.qiuhua.qrolesystem.Main;
import org.qiuhua.qrolesystem.hook.mythicmobs.AXModelBullet;

import java.lang.reflect.Constructor;
import java.util.Collection;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.logging.Level;

public class MythicHook {

    //    public static void castSkill(LivingEntity entity, String skills){
//        castSkill(entity, skills);
//    }


    /**
     * 注册子弹模型
     */
    public static void registerAXModelBullet(){
        Constructor<?> constructor;
        try {
            constructor = ProjectileBulletType.class.getDeclaredConstructor(
                    String.class,
                    Class.class,
                    String[].class
            );
            constructor.setAccessible(true);
            constructor.newInstance("AXMODEL", AXModelBullet.class, new String[0]);
        } catch (Exception e) {
            Main.plugin.getLogger().log(Level.WARNING, "尝试注册模型子弹类型反射失败");
        }
        Main.plugin.getLogger().info("已注册MM模型子弹类型");
    }



    public static Boolean castSkill(String skillName, SkillMetadata data){
        Optional<Skill> maybeSkill = MythicBukkit.inst().getSkillManager().getSkill(skillName);
        if (maybeSkill.isEmpty()){
            return false;
        }
        Skill skill = maybeSkill.get();
        if (skill.isUsable(data, SkillTriggers.API)) {
            skill.execute(data);
        }
        return true;
    }





    public static SkillMetadata getSkillMetadata(Entity e, String skillName) {
        return getSkillMetadata(e, skillName, e.getLocation(), 1.0F);
    }

    public static SkillMetadata getSkillMetadata(Entity e, String skillName, Consumer<SkillMetadata> transformer) {
        return getSkillMetadata(e, skillName, e.getLocation(), 1.0F, transformer);
    }

    public static SkillMetadata getSkillMetadata(Entity e, String skillName, float power) {
        return getSkillMetadata(e, skillName, e.getLocation(), power);
    }

    public static SkillMetadata getSkillMetadata(Entity e, String skillName, float power, Consumer<SkillMetadata> transformer) {
        return getSkillMetadata(e, skillName, e.getLocation(), power, transformer);
    }

    public static SkillMetadata getSkillMetadata(Entity e, String skillName, Location origin) {
        return getSkillMetadata(e, skillName, origin, 1.0F);
    }

    public static SkillMetadata getSkillMetadata(Entity e, String skillName, Location origin, Consumer<SkillMetadata> transformer) {
        return getSkillMetadata(e, skillName, origin, 1.0F, transformer);
    }

    public static SkillMetadata getSkillMetadata(Entity e, String skillName, Location origin, float power) {
        return getSkillMetadata(e, skillName, null, origin, null, null, power);
    }

    public static SkillMetadata getSkillMetadata(Entity e, String skillName, Location origin, float power, Consumer<SkillMetadata> transformer) {
        return getSkillMetadata(e, skillName, null, origin, null, null, power, transformer);
    }

    public static SkillMetadata getSkillMetadata(Entity e, String skillName, Location origin, Collection<Entity> eTargets, Collection<Location> lTargets, float power) {
        return getSkillMetadata(e, skillName, null, origin, eTargets, lTargets, power);
    }

    public static SkillMetadata getSkillMetadata(Entity e, String skillName, Entity trigger, Location origin, Collection<Entity> eTargets, Collection<Location> lTargets, float power) {
        return getSkillMetadata(e, skillName, trigger, origin, eTargets, lTargets, power, null);
    }

    public static SkillMetadata getSkillMetadata(Entity e, String skillName, Entity trigger, Location origin, Collection<Entity> eTargets, Collection<Location> lTargets, float power, Consumer<SkillMetadata> transformer) {
        SkillCaster caster;
        if (e == null) {
            AbstractEntity fakeEntity;
            if (origin != null) {
                fakeEntity = new VirtualEntity(BukkitAdapter.adapt(origin));
            } else if (trigger != null) {
                fakeEntity = new VirtualEntity(BukkitAdapter.adapt(trigger.getLocation()));
            } else {
                fakeEntity = new VirtualEntity();
            }

            caster = new GenericCaster(fakeEntity);
        } else if (MythicBukkit.inst().getMobManager().isActiveMob(e.getUniqueId())) {
            caster = MythicBukkit.inst().getMobManager().getMythicMobInstance(e);
        } else {
            Optional<PlayerData> profile = MythicBukkit.inst().getPlayerManager().getProfile(e.getUniqueId());
            if (profile.isPresent()) {
                caster = profile.get();
            } else {
                caster = new GenericCaster(BukkitAdapter.adapt(e));
            }
        }
        Collection<AbstractEntity> feTargets = Lists.newArrayList();
        Collection<AbstractLocation> flTargets = Lists.newArrayList();
        if (eTargets != null) {
            for(Entity en : eTargets) {
                feTargets.add(BukkitAdapter.adapt(en));
            }
        }

        if (lTargets != null) {
            for(Location l : lTargets) {
                flTargets.add(BukkitAdapter.adapt(l));
            }
        }

        SkillMetadata data = new SkillMetadataImpl(SkillTriggers.API, caster, BukkitAdapter.adapt(trigger), BukkitAdapter.adapt(origin), feTargets, flTargets, power);
        if (transformer != null) {
            transformer.accept(data);
        }
        return data;
    }

}