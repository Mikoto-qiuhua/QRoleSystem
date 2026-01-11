package org.qiuhua.qrolesystem.hook.mythicmobs;

import io.lumine.mythic.api.adapters.AbstractEntity;
import io.lumine.mythic.api.adapters.AbstractLocation;
import io.lumine.mythic.api.adapters.AbstractVector;
import io.lumine.mythic.api.config.MythicLineConfig;
import io.lumine.mythic.api.skills.placeholders.PlaceholderDouble;
import io.lumine.mythic.api.skills.placeholders.PlaceholderInt;
import io.lumine.mythic.bukkit.BukkitAdapter;
import io.lumine.mythic.bukkit.utils.Events;
import io.lumine.mythic.core.logging.MythicLogger;
import io.lumine.mythic.core.skills.SkillMechanic;
import io.lumine.mythic.core.skills.projectiles.Projectile;
import io.lumine.mythic.core.skills.projectiles.ProjectileBullet;
import io.lumine.mythic.core.skills.projectiles.ProjectileBulletType;
import io.lumine.mythic.core.skills.projectiles.ProjectileBulletableTracker;
import org.bukkit.Location;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Arrow;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.util.Vector;


public class AXModelBullet extends ProjectileBullet{
    protected String AXModelID;
    protected PlaceholderDouble scale;

    public AXModelBullet(ProjectileBulletType type, SkillMechanic projectile, MythicLineConfig config) {
        super(type, projectile, config);
        this.AXModelID = config.getString(new String[]{ "modelID","mid" },"");
        this.scale = config.getPlaceholderDouble(new String[]{ "scale","s" },1.0);
    }

    @Override
    public BulletTracker create(ProjectileBulletableTracker projectile, AbstractEntity target) {
        return new AXModelBulletTracker(projectile, target);
    }

    @Override
    public boolean isVirtual() {
        return false;
    }



    public class AXModelBulletTracker extends ProjectileBullet.BulletTracker{
        protected AbstractEntity bullet;

        public AXModelBulletTracker(ProjectileBulletableTracker projectile, AbstractEntity target) {
            super(projectile, target);
            Events.subscribe(EntityDamageByEntityEvent.class)  // 订阅 EntityDamageByEntityEvent
                    .filter((event) -> this.bullet != null)  // 过滤：bullet 不能为 null
                    .filter((event) -> event.getDamager() != null)  // 过滤：攻击者不能为 null
                    .filter((event) -> event.getDamager().getUniqueId().equals(this.bullet.getUniqueId()))  // 过滤：攻击者必须是当前 bullet
                    .handler((event) -> event.setCancelled(true))  // 处理：取消该伤害事件
                    .bindWith(projectile);  // 绑定到某个 projectile 对象（可能是用于自动取消监听）
        }

        @Override
        public void spawn(AbstractLocation start) {
            Location loc = BukkitAdapter.adapt(start);
            AbstractVector currentVelocity = this.getProjectile().getCurrentVelocity();
            Vector delta = BukkitAdapter.adapt(currentVelocity).normalize().multiply(this.getProjectile().getVelocityMagnitude() / 7.6);
            double yaw = Math.atan2(delta.getX(), delta.getZ());
            float newYaw = (float)Math.toDegrees(-yaw);
            loc.setYaw(newYaw);

            AbstractArrow arrow = loc.getWorld().spawn(loc, Arrow.class);
            double scale = PlaceholderDouble.of(String.valueOf(AXModelBullet.this.scale)).get(getProjectile().getData());
            arrow.setCustomName("model:" + AXModelBullet.this.AXModelID + "|" + scale);
            arrow.setPickupStatus(AbstractArrow.PickupStatus.DISALLOWED);
            arrow.setPierceLevel(125);
            arrow.setTicksLived(Integer.MAX_VALUE);
            arrow.setInvulnerable(true);
            arrow.setGravity(false);
            arrow.setSilent(true);
            this.bullet = BukkitAdapter.adapt(arrow);
            this.bullet.setVelocity(this.getProjectile().getCurrentVelocity());
            Projectile.BULLET_ENTITIES.add(this.bullet);
            AXModelBullet.this.getPlugin().getVolatileCodeHandler().getEntityHandler().setHitBox(this.bullet, 0.0F, 0.0F);
            if (this.getProjectile().hasTerminated()) {
                this.bullet.remove();
            }
            if (this.getProjectile().hasTerminated()) {
                this.bullet.remove();
            }


        }

        @Override
        public void tick(AbstractLocation abstractLocation) {
            AbstractVector o = this.bullet.getLocation().toVector();
            AbstractVector n = this.getProjectile().getCurrentLocation().toVector();
            AbstractVector velocity = n.subtract(o).normalize().multiply(this.getProjectile().getVelocityMagnitude());
            if (velocity.isFinite()) {
                this.bullet.setVelocity(velocity);
            } else {
                this.bullet.setVelocity(this.getProjectile().getCurrentVelocity());
            }


        }

        @Override
        public void despawn() {
            this.bullet.remove();
            Projectile.BULLET_ENTITIES.remove(this.bullet);
        }
    }


}

