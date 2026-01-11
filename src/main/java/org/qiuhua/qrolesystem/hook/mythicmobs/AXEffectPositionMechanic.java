package org.qiuhua.qrolesystem.hook.mythicmobs;

import io.lumine.mythic.api.adapters.AbstractEntity;
import io.lumine.mythic.api.adapters.AbstractLocation;
import io.lumine.mythic.api.config.MythicLineConfig;
import io.lumine.mythic.api.skills.ITargetedEntitySkill;
import io.lumine.mythic.api.skills.ITargetedLocationSkill;
import io.lumine.mythic.api.skills.SkillMetadata;
import io.lumine.mythic.api.skills.SkillResult;
import io.lumine.mythic.api.skills.placeholders.PlaceholderFloat;
import io.lumine.mythic.api.skills.placeholders.PlaceholderInt;
import io.lumine.mythic.bukkit.BukkitAdapter;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import priv.seventeen.artist.arcartx.core.effect.ArcartXEffectManager;
import priv.seventeen.artist.arcartx.core.effect.data.EffectPosition;

public class AXEffectPositionMechanic implements ITargetedEntitySkill, ITargetedLocationSkill {

    private final Boolean glow;
    private final String mid;
    private final Boolean pitch;
    private final Boolean yaw;
    private final PlaceholderInt keepTimePlaceholder;
    private final PlaceholderFloat scalePlaceholder;

    public AXEffectPositionMechanic(MythicLineConfig mlc) {
        this.glow = mlc.getBoolean("glow", false);
        this.mid = mlc.getString("mid", null);
        this.pitch = mlc.getBoolean("pitch", true);
            this.yaw = mlc.getBoolean("yaw", true);
        this.keepTimePlaceholder = mlc.getPlaceholderInteger("time", 20);
        this.scalePlaceholder = mlc.getPlaceholderFloat("scale", 1);
    }


    @Override
    public SkillResult castAtEntity(SkillMetadata skillMetadata, AbstractEntity abstractEntity) {
        Entity entity = abstractEntity.getBukkitEntity();
        Boolean pitch = this.pitch;
        Boolean yaw = this.yaw;
        String mid = this.mid;
        int keepTime = this.keepTimePlaceholder.get(skillMetadata, abstractEntity);
        float scale = this.scalePlaceholder.get(skillMetadata, abstractEntity);
        Boolean glow = this.glow;
        EffectPosition effectPosition = EffectPosition.followEntity(entity, 0, 0, yaw, pitch);
        ArcartXEffectManager.spawnModelEffect(entity, mid, scale, keepTime, glow, effectPosition);
        return SkillResult.SUCCESS;
    }

    @Override
    public SkillResult castAtLocation(SkillMetadata skillMetadata, AbstractLocation abstractLocation) {
        int keepTime = this.keepTimePlaceholder.get(skillMetadata);
        float scale = this.scalePlaceholder.get(skillMetadata);
        Location location = BukkitAdapter.adapt(abstractLocation);
        String mid = this.mid;
        Boolean glow = this.glow;
        ArcartXEffectManager.spawnModelEffect(location.getWorld(), location, mid, scale, keepTime, glow);
        return SkillResult.SUCCESS;
    }
}
