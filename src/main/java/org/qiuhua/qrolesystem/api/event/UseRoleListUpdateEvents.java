package org.qiuhua.qrolesystem.api.event;

import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;
import org.qiuhua.qrolesystem.modules.role.RoleData;

public class UseRoleListUpdateEvents extends Event implements Cancellable {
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
    private final Player player;

    @Getter
    private final RoleData roleData;


    public UseRoleListUpdateEvents(Player player, RoleData roleData){
        this.roleData = roleData;
        this.player = player;
    }


}
