package org.qiuhua.qrolesystem.api.event;

import lombok.Getter;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;
import org.qiuhua.qrolesystem.modules.buff.BuffData;
import org.qiuhua.qrolesystem.modules.role.RoleData;

public class RoleBuffRemoveEvents extends Event implements Cancellable {
    @NotNull
    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }
    private static final HandlerList handlers = new HandlerList();

    private boolean cancelled = false;

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean b) {
        cancelled = b;
    }

    @Getter
    private final Entity entity;

    @Getter
    private final RoleData roleData;

    @Getter
    private final BuffData buffData;

    public RoleBuffRemoveEvents(Entity entity, RoleData roleData, BuffData buffData){
        this.entity = entity;
        this.buffData = buffData;
        this.roleData = roleData;
    }


}
